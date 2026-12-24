'use strict';

const config = require('./config');

/**
 * Multi-resource slot availability solver matching the Android client scheduler.
 * Excludes CANCELLED bookings and checks capacity against totalChairsCount.
 */
function calculateAvailableSlots({
  dateIso,
  durationMinutes = 45,
  existingBookings = [],
  branchId = null,
  stylistId = null,
  totalChairsCount = config.TOTAL_CHAIRS
}) {
  const safeDuration = Math.max(15, Number(durationMinutes) || 45);
  const stepMs = safeDuration * 60 * 1000;

  let baseDate;
  if (dateIso && /^\d{4}-\d{2}-\d{2}$/.test(dateIso)) {
    const [y, m, d] = dateIso.split('-').map(Number);
    baseDate = new Date(Date.UTC(y, m - 1, d, 0, 0, 0, 0));
  } else {
    const now = new Date();
    baseDate = new Date(Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate(), 0, 0, 0, 0));
  }

  const dayStart = baseDate.getTime() + config.DEFAULT_OPEN_HOUR * 3600 * 1000;
  const dayEnd = baseDate.getTime() + config.DEFAULT_CLOSE_HOUR * 3600 * 1000;

  const activeBookings = existingBookings.filter((b) => {
    if (b.status === 'CANCELLED') return false;
    if (branchId && b.branchId && b.branchId !== branchId) return false;
    return true;
  });

  const slots = [];
  for (let start = dayStart; start + stepMs <= dayEnd; start += stepMs) {
    const end = start + stepMs;

    let chairConflicts = 0;
    let stylistConflict = false;

    for (const b of activeBookings) {
      const overlaps = start < b.endTimeMillis && end > b.startTimeMillis;
      if (overlaps) {
        chairConflicts++;
        if (stylistId && b.staffId === stylistId) {
          stylistConflict = true;
        }
      }
    }

    const available = chairConflicts < totalChairsCount && !stylistConflict;
    if (available) {
      slots.push({
        startMillis: start,
        endMillis: end,
        isAvailable: true,
        remainingChairs: Math.max(0, totalChairsCount - chairConflicts)
      });
    }
  }

  return slots;
}

function hasBookingConflict(candidate, existingBookings, totalChairsCount = config.TOTAL_CHAIRS) {
  const active = existingBookings.filter(
    (b) => b.status !== 'CANCELLED' && b.id !== candidate.id && (!candidate.branchId || b.branchId === candidate.branchId)
  );

  let overlaps = 0;
  for (const b of active) {
    if (candidate.startTimeMillis < b.endTimeMillis && candidate.endTimeMillis > b.startTimeMillis) {
      overlaps++;
      if (candidate.staffId && b.staffId === candidate.staffId) {
        return { conflict: true, reason: `Stylist ${candidate.staffId} is already booked during this time slot` };
      }
    }
  }

  if (overlaps >= totalChairsCount) {
    return { conflict: true, reason: 'No chairs available during the requested time slot' };
  }

  return { conflict: false };
}

module.exports = {
  calculateAvailableSlots,
  hasBookingConflict
};
