'use strict';

const path = require('node:path');

module.exports = {
  PORT: Number(process.env.PORT || 4000),
  HOST: process.env.HOST || '0.0.0.0',
  DATA_FILE: process.env.DATA_FILE || path.join(__dirname, '..', 'data', 'slotsaloon-db.json'),
  JWT_SECRET: process.env.JWT_SECRET || 'slotsaloon-dev-secret-change-in-production',
  TOKEN_TTL_SECONDS: Number(process.env.TOKEN_TTL_SECONDS || 86400),
  PLATFORM_FEE_LKR: 50.0,
  CURRENCY: 'LKR',
  CLIENT_VERSION: '3.0.0-enterprise',
  DEFAULT_OPEN_HOUR: 9,
  DEFAULT_CLOSE_HOUR: 19,
  TOTAL_CHAIRS: Number(process.env.TOTAL_CHAIRS || 4)
};
