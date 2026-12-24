'use strict';

const fs = require('node:fs');
const path = require('node:path');
const config = require('./config');
const { hashPassword } = require('./auth');
const { createGenesisEntry } = require('./audit');

function createSeedDatabase() {
  const now = Date.now();
  const hour = 3600 * 1000;

  const bookings = [
    {
      id: 'bk_101',
      branchId: 'br_colombo_01',
      staffId: 'st_01',
      serviceId: 'svc_01',
      customerName: 'Senaka Wickramasinghe',
      customerEmail: 'senaka@gmail.com',
      customerPhone: '+94 71 889 0012',
      startTimeMillis: now - hour,
      endTimeMillis: now,
      status: 'COMPLETED',
      platformFeeLkr: config.PLATFORM_FEE_LKR,
      servicePriceLkr: 2500.0,
      isDepositPaid: false,
      createdAt: now - 2 * hour
    },
    {
      id: 'bk_102',
      branchId: 'br_colombo_01',
      staffId: 'st_02',
      serviceId: 'svc_02',
      customerName: 'Nadeesha Perera',
      customerEmail: 'nadeesha.p@yahoo.com',
      customerPhone: '+94 77 554 3210',
      startTimeMillis: now + hour / 2,
      endTimeMillis: now + 2.5 * hour,
      status: 'CONFIRMED',
      platformFeeLkr: config.PLATFORM_FEE_LKR,
      servicePriceLkr: 8500.0,
      isDepositPaid: false,
      createdAt: now - hour
    },
    {
      id: 'bk_103',
      branchId: 'br_colombo_01',
      staffId: 'st_03',
      serviceId: 'svc_03',
      customerName: 'Charith Jayawardena',
      customerEmail: 'charith@outlook.com',
      customerPhone: '+94 70 123 9988',
      startTimeMillis: now + 3 * hour,
      endTimeMillis: now + 4.5 * hour,
      status: 'CONFIRMED',
      platformFeeLkr: config.PLATFORM_FEE_LKR,
      servicePriceLkr: 7000.0,
      isDepositPaid: false,
      createdAt: now - hour
    },
    {
      id: 'bk_104',
      branchId: 'br_colombo_01',
      staffId: 'st_04',
      serviceId: 'svc_04',
      customerName: 'Sanduni Madushani',
      customerEmail: 'sanduni.m@gmail.com',
      customerPhone: '+94 76 667 8899',
      startTimeMillis: now + 5 * hour,
      endTimeMillis: now + 6 * hour,
      status: 'CONFIRMED',
      platformFeeLkr: config.PLATFORM_FEE_LKR,
      servicePriceLkr: 3500.0,
      isDepositPaid: false,
      createdAt: now - hour
    },
    {
      id: 'bk_105',
      branchId: 'br_colombo_01',
      staffId: 'st_01',
      serviceId: 'svc_01',
      customerName: 'Dinesh Gunasekara',
      customerEmail: 'dinesh@gmail.com',
      customerPhone: '+94 72 334 5566',
      startTimeMillis: now + 6 * hour,
      endTimeMillis: now + 7 * hour,
      status: 'PENDING',
      platformFeeLkr: config.PLATFORM_FEE_LKR,
      servicePriceLkr: 2500.0,
      isDepositPaid: false,
      createdAt: now - hour
    }
  ];

  const ledger = bookings.map((b) => ({
    id: `led_${b.id}`,
    salonId: 'sal_crown_01',
    bookingId: b.id,
    amountLkr: b.platformFeeLkr,
    isExempt: true,
    exemptReason: 'Founding Salon Tier Waiver',
    createdAt: b.createdAt
  }));

  return {
    users: [
      {
        id: 'usr_001',
        email: 'owner@thecrownsaloon.lk',
        name: 'Salon Owner',
        passwordHash: hashPassword('crown1234'),
        salonId: 'sal_crown_01',
        salonSlug: 'the-crown-saloon',
        role: 'OWNER',
        createdAt: now
      }
    ],
    salons: [
      {
        id: 'sal_crown_01',
        name: 'The Crown Saloon',
        slug: 'the-crown-saloon',
        ownerEmail: 'owner@thecrownsaloon.lk',
        phone: '+94 11 234 5678',
        primaryColor: '#D97706',
        isFoundingSalon: true,
        createdAt: now
      }
    ],
    branches: [
      {
        id: 'br_colombo_01',
        salonId: 'sal_crown_01',
        name: 'Colombo Flagship Branch',
        address: 'No. 42, Galle Road, Colombo 03, Sri Lanka',
        phone: '+94 11 234 5678',
        timezone: 'Asia/Colombo',
        slotIntervalMinutes: 30
      },
      {
        id: 'br_kandy_02',
        salonId: 'sal_crown_01',
        name: 'Kandy Royal Branch',
        address: 'No. 18, Dalada Veediya, Kandy, Sri Lanka',
        phone: '+94 81 223 4567',
        timezone: 'Asia/Colombo',
        slotIntervalMinutes: 30
      }
    ],
    staff: [
      {
        id: 'st_01',
        branchId: 'br_colombo_01',
        name: 'Roshan Perera',
        email: 'roshan@thecrownsaloon.lk',
        phone: '+94 77 123 4567',
        roleTitle: 'Master Senior Stylist',
        rating: 4.9,
        reviewsCount: 128,
        commissionRate: 0.4,
        specialtyServiceIds: ['svc_01', 'svc_04'],
        isActive: true
      },
      {
        id: 'st_02',
        branchId: 'br_colombo_01',
        name: 'Dilani Fernando',
        email: 'dilani@thecrownsaloon.lk',
        phone: '+94 77 234 5678',
        roleTitle: 'Master Colorist & Chemist',
        rating: 4.8,
        reviewsCount: 95,
        commissionRate: 0.45,
        specialtyServiceIds: ['svc_02', 'svc_05'],
        isActive: true
      },
      {
        id: 'st_03',
        branchId: 'br_colombo_01',
        name: 'Kavinda Silva',
        email: 'kavinda@thecrownsaloon.lk',
        phone: '+94 77 345 6789',
        roleTitle: 'Artistic Director',
        rating: 5.0,
        reviewsCount: 142,
        commissionRate: 0.5,
        specialtyServiceIds: ['svc_01', 'svc_02', 'svc_03'],
        isActive: true
      },
      {
        id: 'st_04',
        branchId: 'br_colombo_01',
        name: 'Anuki Jayasuriya',
        email: 'anuki@thecrownsaloon.lk',
        phone: '+94 77 456 7890',
        roleTitle: 'Scalp & Therapy Specialist',
        rating: 4.7,
        reviewsCount: 64,
        commissionRate: 0.35,
        specialtyServiceIds: ['svc_03', 'svc_04'],
        isActive: true
      }
    ],
    services: [
      {
        id: 'svc_01',
        branchId: 'br_colombo_01',
        category: 'Styling',
        name: 'Signature Precision Fade & Beard Sculpt',
        description: 'Tailored haircut, hot towel treatment, straight razor finish, and organic beard balm.',
        durationMinutes: 45,
        priceLkr: 2500.0,
        requiresPatchTest: false,
        isActive: true
      },
      {
        id: 'svc_02',
        branchId: 'br_colombo_01',
        category: 'Coloring',
        name: 'Balayage & Olaplex Bond Repair',
        description: 'Hand-painted sun-kissed lightening with Olaplex molecular bond builder and custom gloss glaze.',
        durationMinutes: 120,
        priceLkr: 8500.0,
        requiresPatchTest: true,
        isActive: true
      },
      {
        id: 'svc_03',
        branchId: 'br_colombo_01',
        category: 'Treatments',
        name: 'Keratin Smooth Brazilian Therapy',
        description: 'Deep restorative smoothing treatment eliminating frizz for up to 16 weeks.',
        durationMinutes: 90,
        priceLkr: 7000.0,
        requiresPatchTest: false,
        isActive: true
      },
      {
        id: 'svc_04',
        branchId: 'br_colombo_01',
        category: 'Spa',
        name: 'Botanical Scalp Detox & Blowout',
        description: 'Exfoliating botanical clay mask, steam scalp therapy, relaxing neck massage, and bouncy blowout.',
        durationMinutes: 60,
        priceLkr: 3500.0,
        requiresPatchTest: false,
        isActive: true
      },
      {
        id: 'svc_05',
        branchId: 'br_colombo_01',
        category: 'Coloring',
        name: 'Full Platinum Bleach & Tone',
        description: 'Global scalp-to-end lightening followed by custom icy or champagne toner. Strict 48h patch test required.',
        durationMinutes: 150,
        priceLkr: 12000.0,
        requiresPatchTest: true,
        isActive: true
      }
    ],
    bookings,
    ledger,
    triageResponses: [],
    auditLog: [createGenesisEntry()]
  };
}

class JsonDatabase {
  constructor(filePath = config.DATA_FILE) {
    this.filePath = filePath;
    this.data = this.load();
  }

  load() {
    try {
      if (fs.existsSync(this.filePath)) {
        const raw = fs.readFileSync(this.filePath, 'utf8');
        return JSON.parse(raw);
      }
    } catch {
      // Fallback to fresh seed if file is corrupted
    }
    const seeded = createSeedDatabase();
    this.persist(seeded);
    return seeded;
  }

  persist(target = this.data) {
    const dir = path.dirname(this.filePath);
    if (!fs.existsSync(dir)) {
      fs.mkdirSync(dir, { recursive: true });
    }
    const tmp = `${this.filePath}.tmp`;
    fs.writeFileSync(tmp, JSON.stringify(target, null, 2), 'utf8');
    fs.renameSync(tmp, this.filePath);
  }

  save() {
    this.persist(this.data);
  }

  reset() {
    this.data = createSeedDatabase();
    this.save();
    return this.data;
  }
}

module.exports = { JsonDatabase, createSeedDatabase };
