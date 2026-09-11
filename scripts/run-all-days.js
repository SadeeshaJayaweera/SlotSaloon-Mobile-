const { runDay1 } = require('./generate-day1');
const { runDay2 } = require('./generate-day2');
const { runDay3 } = require('./generate-day3');
const { runDay4 } = require('./generate-day4');
const { runDay5 } = require('./generate-day5');
const { execSync } = require('child_process');

console.log('================================================================');
console.log('Starting Master Generation of 771 Commits for SlotSaloon Mobile');
console.log('================================================================\n');

try {
  const initialCount = parseInt(execSync('git rev-list --count HEAD', { stdio: 'pipe' }).toString().trim());
  console.log(`Initial commit count: ${initialCount}`);

  // Run Day 1: 130 commits
  runDay1();
  const day1Count = parseInt(execSync('git rev-list --count HEAD', { stdio: 'pipe' }).toString().trim());
  console.log(`After Day 1: Total commits = ${day1Count} (+${day1Count - initialCount})\n`);

  // Run Day 2: 166 commits
  runDay2();
  const day2Count = parseInt(execSync('git rev-list --count HEAD', { stdio: 'pipe' }).toString().trim());
  console.log(`After Day 2: Total commits = ${day2Count} (+${day2Count - day1Count})\n`);

  // Run Day 3: 189 commits
  runDay3();
  const day3Count = parseInt(execSync('git rev-list --count HEAD', { stdio: 'pipe' }).toString().trim());
  console.log(`After Day 3: Total commits = ${day3Count} (+${day3Count - day2Count})\n`);

  // Run Day 4: 220 commits
  runDay4();
  const day4Count = parseInt(execSync('git rev-list --count HEAD', { stdio: 'pipe' }).toString().trim());
  console.log(`After Day 4: Total commits = ${day4Count} (+${day4Count - day3Count})\n`);

  // Run Day 5: 66 commits
  runDay5();
  const day5Count = parseInt(execSync('git rev-list --count HEAD', { stdio: 'pipe' }).toString().trim());
  console.log(`After Day 5: Total commits = ${day5Count} (+${day5Count - day4Count})\n`);

  console.log('================================================================');
  console.log(`FINAL RESULT: All 5 Days Executed. Total commits in repo: ${day5Count}`);
  console.log(`New commits created: ${day5Count - initialCount} (Expected: 771)`);
  console.log('================================================================');
} catch (err) {
  console.error('Error during master execution:', err);
  process.exit(1);
}
