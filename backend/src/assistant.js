'use strict';

function formatLkr(amount) {
  return `LKR ${Number(amount || 0).toLocaleString('en-US', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2
  })}`;
}

function generateAssistantReply(prompt, db) {
  const lower = String(prompt || '').toLowerCase();
  const salon = db.salons[0] || { name: 'SlotSaloon' };

  if (lower.includes('stylist') || lower.includes('staff') || lower.includes('team') || lower.includes('who')) {
    const list = db.staff.filter((s) => s.isActive !== false);
    if (list.length === 0) return 'No stylists are currently active.';
    const lines = list.map((s) => `• ${s.name} — ${s.roleTitle} (★ ${Number(s.rating || 5).toFixed(1)})`);
    return `Our specialists at ${salon.name}:\n${lines.join('\n')}`;
  }

  if (lower.includes('price') || lower.includes('lkr') || lower.includes('cost') || lower.includes('service') || lower.includes('menu')) {
    const list = db.services.filter((s) => s.isActive !== false);
    if (list.length === 0) return 'No services are currently listed.';
    const lines = list.map(
      (s) => `• ${s.name}: ${formatLkr(s.priceLkr)} (${s.durationMinutes}m${s.requiresPatchTest ? ', 48h patch test' : ''})`
    );
    return `Live Service Menu at ${salon.name}:\n${lines.join('\n')}`;
  }

  if (lower.includes('summary') || lower.includes('revenue') || lower.includes('today') || lower.includes('kpi')) {
    const activeCount = db.bookings.filter((b) => b.status === 'CONFIRMED' || b.status === 'PENDING').length;
    const completedCount = db.bookings.filter((b) => b.status === 'COMPLETED').length;
    const gross = db.bookings
      .filter((b) => b.status !== 'CANCELLED')
      .reduce((sum, b) => sum + Number(b.servicePriceLkr || 0), 0);
    const waived = db.ledger
      .filter((e) => e.isExempt)
      .reduce((sum, e) => sum + Number(e.amountLkr || 0), 0);
    return `${salon.name} Live Summary:\n• Active bookings: ${activeCount}\n• Completed bookings: ${completedCount}\n• Projected revenue: ${formatLkr(gross)}\n• Fees waived: ${formatLkr(waived)}`;
  }

  if (lower.includes('color') || lower.includes('bleach') || lower.includes('dye') || lower.includes('patch') || lower.includes('allergy')) {
    return 'Clinical Safety Guideline:\nAll chemical coloring and bleaching services require a mandatory 48-hour skin patch test and signed digital waiver before confirmation. Clients with prior PPD or henna reactions are flagged as contraindicated.';
  }

  if (lower.includes('booking') || lower.includes('appointment') || lower.includes('slot') || lower.includes('book')) {
    const activeCount = db.bookings.filter((b) => b.status === 'CONFIRMED' || b.status === 'PENDING').length;
    return `We currently have ${activeCount} active bookings and ${db.staff.length} specialists across ${db.branches.length} branches. Use /api/slots to inspect open intervals and /api/bookings to confirm your appointment.`;
  }

  return `Hello! I am your ${salon.name} AI Concierge. Ask about services, pricing, stylists, today's revenue summary, or 48-hour patch test guidelines.`;
}

module.exports = { generateAssistantReply, formatLkr };
