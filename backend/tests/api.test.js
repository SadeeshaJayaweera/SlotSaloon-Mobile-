'use strict';

const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { createServer } = require('../src/server');

async function startTempServer() {
  const tmpDir = fs.mkdtempSync(path.join(os.tmpdir(), 'slotsaloon-test-'));
  const dataFile = path.join(tmpDir, 'db.json');
  const server = createServer({ dataFile });
  await new Promise((resolve) => server.listen(0, '127.0.0.1', resolve));
  const { port } = server.address();
  const baseUrl = `http://127.0.0.1:${port}`;
  return {
    server,
    baseUrl,
    cleanup: async () => {
      await new Promise((resolve) => server.close(resolve));
      fs.rmSync(tmpDir, { recursive: true, force: true });
    }
  };
}

async function jsonReq(baseUrl, method, route, body, token) {
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers.Authorization = `Bearer ${token}`;
  const res = await fetch(`${baseUrl}${route}`, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined
  });
  const data = await res.json();
  return { status: res.status, data };
}

test('SlotSaloon Backend End-to-End API', async (t) => {
  const { baseUrl, cleanup } = await startTempServer();
  t.after(cleanup);

  let token = '';

  await t.test('GET /api/health returns ok and valid audit chain', async () => {
    const { status, data } = await jsonReq(baseUrl, 'GET', '/api/health');
    assert.equal(status, 200);
    assert.equal(data.status, 'ok');
    assert.equal(data.auditChainValid, true);
    assert.equal(data.counts.staff, 4);
    assert.equal(data.counts.services, 5);
  });

  await t.test('POST /api/auth/login authenticates demo owner and rejects bad password', async () => {
    const bad = await jsonReq(baseUrl, 'POST', '/api/auth/login', {
      email: 'owner@thecrownsaloon.lk',
      password: 'wrong'
    });
    assert.equal(bad.status, 401);

    const ok = await jsonReq(baseUrl, 'POST', '/api/auth/login', {
      email: 'owner@thecrownsaloon.lk',
      password: 'crown1234'
    });
    assert.equal(ok.status, 200);
    assert.ok(ok.data.accessToken);
    assert.equal(ok.data.user.role, 'OWNER');
    token = ok.data.accessToken;
  });

  await t.test('POST /api/auth/register creates new workspace and blocks duplicates', async () => {
    const reg = await jsonReq(baseUrl, 'POST', '/api/auth/register', {
      salonName: 'Luxe Studio',
      ownerName: 'Kasun Silva',
      email: 'kasun@luxestudio.lk',
      password: 'securePassword1'
    });
    assert.equal(reg.status, 201);
    assert.equal(reg.data.salon.name, 'Luxe Studio');

    const dup = await jsonReq(baseUrl, 'POST', '/api/auth/register', {
      salonName: 'Luxe Studio 2',
      ownerName: 'Kasun Silva',
      email: 'kasun@luxestudio.lk',
      password: 'securePassword1'
    });
    assert.equal(dup.status, 409);
  });

  await t.test('Staff CRUD works end-to-end', async () => {
    const created = await jsonReq(baseUrl, 'POST', '/api/staff', {
      name: 'Nimali Perera',
      roleTitle: 'Senior Stylist',
      commissionRate: 0.42
    }, token);
    assert.equal(created.status, 201);
    const id = created.data.id;

    const updated = await jsonReq(baseUrl, 'PUT', `/api/staff/${id}`, {
      roleTitle: 'Lead Director'
    }, token);
    assert.equal(updated.status, 200);
    assert.equal(updated.data.roleTitle, 'Lead Director');

    const del = await jsonReq(baseUrl, 'DELETE', `/api/staff/${id}`, undefined, token);
    assert.equal(del.status, 200);
    assert.equal(del.data.deleted, true);
  });

  await t.test('Services CRUD & category filtering', async () => {
    const created = await jsonReq(baseUrl, 'POST', '/api/services', {
      category: 'Spa',
      name: 'Moroccan Oil Head Spa',
      durationMinutes: 60,
      priceLkr: 4500
    }, token);
    assert.equal(created.status, 201);

    const spaOnly = await jsonReq(baseUrl, 'GET', '/api/services?category=Spa');
    assert.equal(spaOnly.status, 200);
    assert.ok(spaOnly.data.some((s) => s.id === created.data.id));
  });

  await t.test('Slots, booking conflict detection, status PATCH, and ledger', async () => {
    const slots = await jsonReq(baseUrl, 'GET', '/api/slots?date=2027-01-15&serviceId=svc_01');
    assert.equal(slots.status, 200);
    assert.ok(slots.data.length > 0);

    const slot = slots.data[0];
    const b1 = await jsonReq(baseUrl, 'POST', '/api/bookings', {
      branchId: 'br_colombo_01',
      staffId: 'st_01',
      serviceId: 'svc_01',
      customerName: 'Test Client A',
      customerEmail: 'a@test.lk',
      customerPhone: '+94 77 111 2222',
      startTimeMillis: slot.startMillis,
      endTimeMillis: slot.endMillis
    }, token);
    assert.equal(b1.status, 201);

    // Double-booking exact same stylist + slot returns 409
    const conflict = await jsonReq(baseUrl, 'POST', '/api/bookings', {
      branchId: 'br_colombo_01',
      staffId: 'st_01',
      serviceId: 'svc_01',
      customerName: 'Test Client B',
      customerEmail: 'b@test.lk',
      startTimeMillis: slot.startMillis,
      endTimeMillis: slot.endMillis
    }, token);
    assert.equal(conflict.status, 409);

    const patched = await jsonReq(baseUrl, 'PATCH', `/api/bookings/${b1.data.id}/status`, {
      status: 'COMPLETED'
    }, token);
    assert.equal(patched.status, 200);
    assert.equal(patched.data.status, 'COMPLETED');

    const ledger = await jsonReq(baseUrl, 'GET', '/api/ledger');
    assert.equal(ledger.status, 200);
    assert.ok(ledger.data.summary.totalEntries >= 6);
    assert.ok(ledger.data.summary.waivedFeesLkr >= 300);
  });

  await t.test('Triage waiver, AI Concierge, and Audit Chain verification', async () => {
    const triage = await jsonReq(baseUrl, 'POST', '/api/triage', {
      customerId: 'a@test.lk',
      serviceId: 'svc_02',
      riskScore: 10,
      patchTestPassed: true,
      isWaiverSigned: true
    }, token);
    assert.equal(triage.status, 201);

    const ai = await jsonReq(baseUrl, 'POST', '/api/assistant/chat', {
      message: 'Who are our stylists?'
    });
    assert.equal(ai.status, 200);
    assert.ok(ai.data.reply.includes('Roshan Perera'));

    const audit = await jsonReq(baseUrl, 'GET', '/api/audit');
    assert.equal(audit.status, 200);
    assert.equal(audit.data.verification.valid, true);
    assert.ok(audit.data.entries.length >= 10);
  });
});
