'use strict';

const crypto = require('node:crypto');

const GENESIS_HASH = '0'.repeat(64);

function sha256(input) {
  return crypto.createHash('sha256').update(String(input)).digest('hex');
}

function calculateEntryHash(entry) {
  return sha256(
    `${entry.index}|${entry.timestamp}|${entry.action}|${entry.actorId}|${entry.resourceId}|${entry.details}|${entry.previousHash}`
  );
}

function createGenesisEntry() {
  const entry = {
    index: 0,
    timestamp: Date.now(),
    action: 'GENESIS',
    actorId: 'SYSTEM',
    resourceId: 'ROOT',
    details: 'SlotSaloon Enterprise Server Audit Chain Initialized',
    previousHash: GENESIS_HASH
  };
  entry.currentHash = calculateEntryHash(entry);
  return entry;
}

function appendAudit(db, action, actorId, resourceId, details) {
  if (!Array.isArray(db.auditLog) || db.auditLog.length === 0) {
    db.auditLog = [createGenesisEntry()];
  }
  const prev = db.auditLog[db.auditLog.length - 1];
  const entry = {
    index: prev.index + 1,
    timestamp: Date.now(),
    action: String(action),
    actorId: String(actorId || 'SYSTEM'),
    resourceId: String(resourceId || 'NONE'),
    details: String(details || ''),
    previousHash: prev.currentHash
  };
  entry.currentHash = calculateEntryHash(entry);
  db.auditLog.push(entry);
  return entry;
}

function verifyAuditChain(auditLog) {
  if (!Array.isArray(auditLog) || auditLog.length === 0) {
    return { valid: false, length: 0, error: 'Audit log is empty' };
  }
  if (auditLog[0].previousHash !== GENESIS_HASH) {
    return { valid: false, length: auditLog.length, error: 'Invalid genesis previousHash' };
  }
  for (let i = 0; i < auditLog.length; i++) {
    const entry = auditLog[i];
    const expectedHash = calculateEntryHash(entry);
    if (entry.currentHash !== expectedHash) {
      return { valid: false, length: auditLog.length, error: `Hash mismatch at index ${i}` };
    }
    if (i > 0 && entry.previousHash !== auditLog[i - 1].currentHash) {
      return { valid: false, length: auditLog.length, error: `Chain break at index ${i}` };
    }
  }
  return { valid: true, length: auditLog.length, tipHash: auditLog[auditLog.length - 1].currentHash };
}

module.exports = {
  GENESIS_HASH,
  sha256,
  createGenesisEntry,
  appendAudit,
  verifyAuditChain
};
