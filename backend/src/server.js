'use strict';

const http = require('node:http');
const { URL } = require('node:url');
const config = require('./config');
const { JsonDatabase } = require('./db');
const { hashPassword, verifyPassword, signToken, verifyToken, extractBearerToken } = require('./auth');
const { calculateAvailableSlots, hasBookingConflict } = require('./scheduler');
const { appendAudit, verifyAuditChain } = require('./audit');
const { generateAssistantReply } = require('./assistant');

const VALID_STATUSES = new Set(['PENDING', 'CONFIRMED', 'COMPLETED', 'CANCELLED']);

function sendJson(res, statusCode, payload) {
  const body = JSON.stringify(payload);
  res.writeHead(statusCode, {
    'Content-Type': 'application/json; charset=utf-8',
    'Content-Length': Buffer.byteLength(body),
    'Access-Control-Allow-Origin': '*',
    'Access-Control-Allow-Headers': 'Content-Type, Authorization, X-Client-Platform',
    'Access-Control-Allow-Methods': 'GET, POST, PUT, PATCH, DELETE, OPTIONS'
  });
  res.end(body);
}

function readJsonBody(req) {
  return new Promise((resolve, reject) => {
    let raw = '';
    req.on('data', (chunk) => {
      raw += chunk;
      if (raw.length > 5 * 1024 * 1024) {
        reject(new Error('Request body too large'));
        req.destroy();
      }
    });
    req.on('end', () => {
      if (!raw.trim()) return resolve({});
      try {
        resolve(JSON.parse(raw));
      } catch {
        reject(new Error('Invalid JSON payload'));
      }
    });
    req.on('error', reject);
  });
}

function createServer(options = {}) {
  const db = new JsonDatabase(options.dataFile || config.DATA_FILE);

  const server = http.createServer(async (req, res) => {
    if (req.method === 'OPTIONS') {
      res.writeHead(204, {
        'Access-Control-Allow-Origin': '*',
        'Access-Control-Allow-Headers': 'Content-Type, Authorization, X-Client-Platform',
        'Access-Control-Allow-Methods': 'GET, POST, PUT, PATCH, DELETE, OPTIONS'
      });
      return res.end();
    }

    const parsedUrl = new URL(req.url, `http://${req.headers.host || 'localhost'}`);
    const pathname = parsedUrl.pathname.replace(/\/+$/, '') || '/';
    const query = parsedUrl.searchParams;
    const method = req.method;

    const getActor = () => {
      const token = extractBearerToken(req);
      const claims = verifyToken(token);
      return claims ? claims.email : 'anonymous';
    };

    try {
      // ---- Health ----
      if (method === 'GET' && pathname === '/api/health') {
        const auditStatus = verifyAuditChain(db.data.auditLog);
        return sendJson(res, 200, {
          status: 'ok',
          service: 'slotsaloon-backend',
          version: config.CLIENT_VERSION,
          currency: config.CURRENCY,
          timestamp: Date.now(),
          auditChainValid: auditStatus.valid,
          counts: {
            salons: db.data.salons.length,
            branches: db.data.branches.length,
            staff: db.data.staff.length,
            services: db.data.services.length,
            bookings: db.data.bookings.length
          }
        });
      }

      // ---- Auth ----
      if (method === 'POST' && pathname === '/api/auth/login') {
        const body = await readJsonBody(req);
        const email = String(body.email || '').trim().toLowerCase();
        const password = String(body.password || '');
        const user = db.data.users.find((u) => u.email.toLowerCase() === email);
        if (!user || !verifyPassword(password, user.passwordHash)) {
          return sendJson(res, 401, { error: 'Invalid email or password' });
        }
        const accessToken = signToken({
          sub: user.id,
          email: user.email,
          role: user.role,
          salonId: user.salonId
        });
        const refreshToken = signToken({ sub: user.id, type: 'refresh' }, 7 * 86400);
        appendAudit(db.data, 'USER_LOGIN', user.email, user.id, 'Authenticated via password');
        db.save();
        return sendJson(res, 200, {
          accessToken,
          refreshToken,
          expiresIn: config.TOKEN_TTL_SECONDS,
          user: {
            id: user.id,
            email: user.email,
            name: user.name,
            salonId: user.salonId,
            salonSlug: user.salonSlug,
            role: user.role
          }
        });
      }

      if (method === 'POST' && pathname === '/api/auth/register') {
        const body = await readJsonBody(req);
        const salonName = String(body.salonName || '').trim();
        const ownerName = String(body.ownerName || '').trim();
        const email = String(body.email || '').trim().toLowerCase();
        const password = String(body.password || '');
        const branchAddress = String(body.branchAddress || 'Colombo, Sri Lanka').trim();

        if (!salonName || !ownerName || !email || password.length < 6) {
          return sendJson(res, 400, { error: 'salonName, ownerName, email, and password (6+ chars) are required' });
        }
        if (db.data.users.some((u) => u.email.toLowerCase() === email)) {
          return sendJson(res, 409, { error: 'An account with this email already exists' });
        }

        const now = Date.now();
        const salonId = `sal_${now}`;
        const slug = salonName.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '') || salonId;
        const branchId = `br_${now}`;
        const userId = `usr_${now}`;

        const salon = {
          id: salonId,
          name: salonName,
          slug,
          ownerEmail: email,
          phone: body.phone || '+94 11 000 0000',
          primaryColor: '#D97706',
          isFoundingSalon: true,
          createdAt: now
        };
        const branch = {
          id: branchId,
          salonId,
          name: `${salonName} - Main Branch`,
          address: branchAddress,
          phone: salon.phone,
          timezone: 'Asia/Colombo',
          slotIntervalMinutes: 30
        };
        const user = {
          id: userId,
          email,
          name: ownerName,
          passwordHash: hashPassword(password),
          salonId,
          salonSlug: slug,
          role: 'OWNER',
          createdAt: now
        };

        db.data.salons.push(salon);
        db.data.branches.push(branch);
        db.data.users.push(user);
        appendAudit(db.data, 'SALON_WORKSPACE_CREATED', email, salonId, `Created workspace: ${salonName}`);
        db.save();

        const accessToken = signToken({ sub: userId, email, role: 'OWNER', salonId });
        const refreshToken = signToken({ sub: userId, type: 'refresh' }, 7 * 86400);
        return sendJson(res, 201, {
          accessToken,
          refreshToken,
          expiresIn: config.TOKEN_TTL_SECONDS,
          salon,
          branch,
          user: { id: userId, email, name: ownerName, salonId, salonSlug: slug, role: 'OWNER' }
        });
      }

      // ---- Salons ----
      const salonMatch = pathname.match(/^\/api\/salons\/([^/]+)$/);
      if (salonMatch) {
        const key = decodeURIComponent(salonMatch[1]);
        const salon = db.data.salons.find((s) => s.slug === key || s.id === key);
        if (!salon) return sendJson(res, 404, { error: 'Salon not found' });

        if (method === 'GET') {
          return sendJson(res, 200, salon);
        }
        if (method === 'PUT' || method === 'PATCH') {
          const body = await readJsonBody(req);
          if (body.name) salon.name = String(body.name).trim();
          if (body.ownerEmail) salon.ownerEmail = String(body.ownerEmail).trim();
          if (body.phone) salon.phone = String(body.phone).trim();
          if (body.primaryColor) salon.primaryColor = String(body.primaryColor).trim();
          appendAudit(db.data, 'SALON_UPDATED', getActor(), salon.id, `Updated salon: ${salon.name}`);
          db.save();
          return sendJson(res, 200, salon);
        }
      }

      // ---- Branches ----
      if (method === 'GET' && pathname === '/api/branches') {
        const salonId = query.get('salonId');
        const list = salonId
          ? db.data.branches.filter((b) => b.salonId === salonId)
          : db.data.branches;
        return sendJson(res, 200, list);
      }

      if (method === 'POST' && pathname === '/api/branches') {
        const body = await readJsonBody(req);
        if (!body.name) return sendJson(res, 400, { error: 'Branch name is required' });
        const branch = {
          id: body.id || `br_${Date.now()}`,
          salonId: body.salonId || (db.data.salons[0] && db.data.salons[0].id) || 'sal_crown_01',
          name: String(body.name).trim(),
          address: String(body.address || 'Colombo, Sri Lanka').trim(),
          phone: String(body.phone || '+94 11 000 0000').trim(),
          timezone: String(body.timezone || 'Asia/Colombo'),
          slotIntervalMinutes: Number(body.slotIntervalMinutes || 30)
        };
        db.data.branches.push(branch);
        appendAudit(db.data, 'BRANCH_ADDED', getActor(), branch.id, `Added branch: ${branch.name}`);
        db.save();
        return sendJson(res, 201, branch);
      }

      // ---- Staff ----
      if (method === 'GET' && pathname === '/api/staff') {
        const branchId = query.get('branchId');
        const list = branchId ? db.data.staff.filter((s) => s.branchId === branchId) : db.data.staff;
        return sendJson(res, 200, list);
      }

      if (method === 'POST' && pathname === '/api/staff') {
        const body = await readJsonBody(req);
        if (!body.name) return sendJson(res, 400, { error: 'Staff name is required' });
        const staff = {
          id: body.id || `st_${Date.now()}`,
          branchId: body.branchId || 'br_colombo_01',
          name: String(body.name).trim(),
          email: String(body.email || '').trim(),
          phone: String(body.phone || '').trim(),
          roleTitle: String(body.roleTitle || 'Stylist').trim(),
          rating: Number(body.rating || 5.0),
          reviewsCount: Number(body.reviewsCount || 0),
          commissionRate: Number(body.commissionRate ?? 0.4),
          specialtyServiceIds: Array.isArray(body.specialtyServiceIds) ? body.specialtyServiceIds : [],
          isActive: body.isActive !== false
        };
        db.data.staff.push(staff);
        appendAudit(db.data, 'STAFF_ADDED', getActor(), staff.id, `Added staff: ${staff.name}`);
        db.save();
        return sendJson(res, 201, staff);
      }

      const staffMatch = pathname.match(/^\/api\/staff\/([^/]+)$/);
      if (staffMatch) {
        const id = decodeURIComponent(staffMatch[1]);
        const idx = db.data.staff.findIndex((s) => s.id === id);
        if (idx === -1) return sendJson(res, 404, { error: 'Staff member not found' });

        if (method === 'PUT' || method === 'PATCH') {
          const body = await readJsonBody(req);
          db.data.staff[idx] = { ...db.data.staff[idx], ...body, id };
          appendAudit(db.data, 'STAFF_UPDATED', getActor(), id, `Updated staff: ${db.data.staff[idx].name}`);
          db.save();
          return sendJson(res, 200, db.data.staff[idx]);
        }
        if (method === 'DELETE') {
          const [removed] = db.data.staff.splice(idx, 1);
          appendAudit(db.data, 'STAFF_REMOVED', getActor(), id, `Removed staff: ${removed.name}`);
          db.save();
          return sendJson(res, 200, { deleted: true, id });
        }
      }

      // ---- Services ----
      if (method === 'GET' && pathname === '/api/services') {
        const branchId = query.get('branchId');
        const category = query.get('category');
        let list = db.data.services;
        if (branchId) list = list.filter((s) => s.branchId === branchId);
        if (category) list = list.filter((s) => s.category.toLowerCase() === category.toLowerCase());
        return sendJson(res, 200, list);
      }

      if (method === 'POST' && pathname === '/api/services') {
        const body = await readJsonBody(req);
        if (!body.name || body.priceLkr == null) {
          return sendJson(res, 400, { error: 'Service name and priceLkr are required' });
        }
        const service = {
          id: body.id || `svc_${Date.now()}`,
          branchId: body.branchId || 'br_colombo_01',
          category: String(body.category || 'Styling').trim(),
          name: String(body.name).trim(),
          description: String(body.description || '').trim(),
          durationMinutes: Math.max(15, Number(body.durationMinutes || 60)),
          priceLkr: Number(body.priceLkr),
          requiresPatchTest: Boolean(body.requiresPatchTest),
          isActive: body.isActive !== false
        };
        db.data.services.push(service);
        appendAudit(db.data, 'SERVICE_ADDED', getActor(), service.id, `Added service: ${service.name}`);
        db.save();
        return sendJson(res, 201, service);
      }

      const svcMatch = pathname.match(/^\/api\/services\/([^/]+)$/);
      if (svcMatch) {
        const id = decodeURIComponent(svcMatch[1]);
        const idx = db.data.services.findIndex((s) => s.id === id);
        if (idx === -1) return sendJson(res, 404, { error: 'Service not found' });

        if (method === 'PUT' || method === 'PATCH') {
          const body = await readJsonBody(req);
          db.data.services[idx] = { ...db.data.services[idx], ...body, id };
          appendAudit(db.data, 'SERVICE_UPDATED', getActor(), id, `Updated service: ${db.data.services[idx].name}`);
          db.save();
          return sendJson(res, 200, db.data.services[idx]);
        }
        if (method === 'DELETE') {
          const [removed] = db.data.services.splice(idx, 1);
          appendAudit(db.data, 'SERVICE_DELETED', getActor(), id, `Deleted service: ${removed.name}`);
          db.save();
          return sendJson(res, 200, { deleted: true, id });
        }
      }

      // ---- Slots ----
      if (method === 'GET' && pathname === '/api/slots') {
        const branchId = query.get('branchId');
        const serviceId = query.get('serviceId');
        const stylistId = query.get('stylistId');
        const dateIso = query.get('date');

        const svc = db.data.services.find((s) => s.id === serviceId);
        const durationMinutes = svc ? svc.durationMinutes : Number(query.get('durationMinutes') || 45);
        const chairs = Math.max(config.TOTAL_CHAIRS, db.data.staff.length);

        const slots = calculateAvailableSlots({
          dateIso,
          durationMinutes,
          existingBookings: db.data.bookings,
          branchId,
          stylistId,
          totalChairsCount: chairs
        });
        return sendJson(res, 200, slots);
      }

      // ---- Bookings ----
      if (method === 'GET' && pathname === '/api/bookings') {
        const status = query.get('status');
        const branchId = query.get('branchId');
        let list = db.data.bookings;
        if (status) list = list.filter((b) => b.status === status.toUpperCase());
        if (branchId) list = list.filter((b) => b.branchId === branchId);
        return sendJson(res, 200, list);
      }

      if (method === 'POST' && pathname === '/api/bookings') {
        const body = await readJsonBody(req);
        if (!body.customerName || !body.startTimeMillis) {
          return sendJson(res, 400, { error: 'customerName and startTimeMillis are required' });
        }

        const svc = db.data.services.find((s) => s.id === body.serviceId);
        const durationMs = (svc ? svc.durationMinutes : 60) * 60 * 1000;
        const startTimeMillis = Number(body.startTimeMillis);
        const endTimeMillis = Number(body.endTimeMillis || startTimeMillis + durationMs);
        const booking = {
          id: body.id || `bk_${Date.now()}`,
          branchId: body.branchId || 'br_colombo_01',
          staffId: body.staffId || (db.data.staff[0] && db.data.staff[0].id) || 'st_01',
          serviceId: body.serviceId || (svc && svc.id) || 'svc_01',
          customerName: String(body.customerName).trim(),
          customerEmail: String(body.customerEmail || '').trim(),
          customerPhone: String(body.customerPhone || '').trim(),
          startTimeMillis,
          endTimeMillis,
          status: VALID_STATUSES.has(body.status) ? body.status : 'CONFIRMED',
          platformFeeLkr: Number(body.platformFeeLkr ?? config.PLATFORM_FEE_LKR),
          servicePriceLkr: Number(body.servicePriceLkr ?? (svc ? svc.priceLkr : 2500.0)),
          isDepositPaid: Boolean(body.isDepositPaid),
          createdAt: Date.now()
        };

        // Idempotent upsert if same ID already synced
        const existingIdx = db.data.bookings.findIndex((b) => b.id === booking.id);
        if (existingIdx !== -1) {
          db.data.bookings[existingIdx] = { ...db.data.bookings[existingIdx], ...booking };
          db.save();
          return sendJson(res, 200, db.data.bookings[existingIdx]);
        }

        const chairs = Math.max(config.TOTAL_CHAIRS, db.data.staff.length);
        const check = hasBookingConflict(booking, db.data.bookings, chairs);
        if (check.conflict && !body.allowWalkInOverride) {
          return sendJson(res, 409, { error: check.reason });
        }

        const salon = db.data.salons[0] || { id: 'sal_crown_01', isFoundingSalon: true };
        db.data.bookings.unshift(booking);
        db.data.ledger.unshift({
          id: `led_${booking.id}`,
          salonId: salon.id,
          bookingId: booking.id,
          amountLkr: booking.platformFeeLkr,
          isExempt: Boolean(salon.isFoundingSalon),
          exemptReason: salon.isFoundingSalon ? 'Founding Salon Tier Waiver' : null,
          createdAt: booking.createdAt
        });
        appendAudit(
          db.data,
          'BOOKING_CONFIRMED',
          booking.customerEmail || getActor(),
          booking.id,
          `Confirmed booking for ${booking.customerName} (${booking.servicePriceLkr} LKR)`
        );
        db.save();
        return sendJson(res, 201, booking);
      }

      const bookingStatusMatch = pathname.match(/^\/api\/bookings\/([^/]+)\/status$/);
      if (bookingStatusMatch && (method === 'PATCH' || method === 'PUT')) {
        const id = decodeURIComponent(bookingStatusMatch[1]);
        const booking = db.data.bookings.find((b) => b.id === id);
        if (!booking) return sendJson(res, 404, { error: 'Booking not found' });
        const body = await readJsonBody(req);
        const status = String(body.status || '').toUpperCase();
        if (!VALID_STATUSES.has(status)) {
          return sendJson(res, 400, { error: `Invalid status. Allowed: ${[...VALID_STATUSES].join(', ')}` });
        }
        booking.status = status;
        appendAudit(db.data, `BOOKING_${status}`, getActor(), id, `Status updated to ${status}`);
        db.save();
        return sendJson(res, 200, booking);
      }

      const bookingMatch = pathname.match(/^\/api\/bookings\/([^/]+)$/);
      if (bookingMatch) {
        const id = decodeURIComponent(bookingMatch[1]);
        const idx = db.data.bookings.findIndex((b) => b.id === id);
        if (idx === -1) return sendJson(res, 404, { error: 'Booking not found' });

        if (method === 'GET') return sendJson(res, 200, db.data.bookings[idx]);
        if (method === 'DELETE') {
          const [removed] = db.data.bookings.splice(idx, 1);
          appendAudit(db.data, 'BOOKING_DELETED', getActor(), id, `Deleted booking for ${removed.customerName}`);
          db.save();
          return sendJson(res, 200, { deleted: true, id });
        }
      }

      // ---- Ledger ----
      if (method === 'GET' && pathname === '/api/ledger') {
        const grossRevenueLkr = db.data.bookings
          .filter((b) => b.status !== 'CANCELLED')
          .reduce((sum, b) => sum + Number(b.servicePriceLkr || 0), 0);
        const waivedFeesLkr = db.data.ledger
          .filter((e) => e.isExempt)
          .reduce((sum, e) => sum + Number(e.amountLkr || 0), 0);
        const payableFeesLkr = db.data.ledger
          .filter((e) => !e.isExempt)
          .reduce((sum, e) => sum + Number(e.amountLkr || 0), 0);
        return sendJson(res, 200, {
          entries: db.data.ledger,
          summary: {
            totalEntries: db.data.ledger.length,
            grossRevenueLkr,
            waivedFeesLkr,
            payableFeesLkr
          }
        });
      }

      // ---- Clinical Triage & Waivers ----
      if (method === 'GET' && pathname === '/api/triage') {
        return sendJson(res, 200, db.data.triageResponses);
      }

      if (method === 'POST' && pathname === '/api/triage') {
        const body = await readJsonBody(req);
        const record = {
          responseId: body.responseId || `tri_${Date.now()}`,
          customerId: String(body.customerId || '').trim(),
          serviceId: String(body.serviceId || '').trim(),
          answersJson: String(body.answersJson || '{}'),
          riskScore: Number(body.riskScore || 0),
          patchTestPassed: Boolean(body.patchTestPassed),
          isWaiverSigned: Boolean(body.isWaiverSigned),
          recordedAt: Date.now()
        };
        db.data.triageResponses.unshift(record);
        appendAudit(db.data, 'TRIAGE_RECORDED', record.customerId || getActor(), record.responseId, 'Clinical triage & waiver stored');
        db.save();
        return sendJson(res, 201, record);
      }

      // ---- AI Concierge ----
      if (method === 'POST' && pathname === '/api/assistant/chat') {
        const body = await readJsonBody(req);
        const message = body.message || body.prompt || '';
        const reply = generateAssistantReply(message, db.data);
        return sendJson(res, 200, { reply, timestamp: String(Date.now()) });
      }

      // ---- Audit Ledger ----
      if (method === 'GET' && pathname === '/api/audit') {
        return sendJson(res, 200, {
          entries: db.data.auditLog,
          verification: verifyAuditChain(db.data.auditLog)
        });
      }

      return sendJson(res, 404, { error: `Route not found: ${method} ${pathname}` });
    } catch (err) {
      return sendJson(res, 400, { error: err.message || 'Bad request' });
    }
  });

  server.db = db;
  return server;
}

if (require.main === module) {
  const server = createServer();
  server.listen(config.PORT, config.HOST, () => {
    console.log(`SlotSaloon backend listening on http://${config.HOST}:${config.PORT}`);
    console.log(`Data store: ${config.DATA_FILE}`);
  });
}

module.exports = { createServer };
