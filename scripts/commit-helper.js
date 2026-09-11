const { execSync } = require('child_process');
const fs = require('fs');
const path = require('path');

const AUTHOR_NAME = 'Sadeesha Jayaweera';
const AUTHOR_EMAIL = '132116738+SadeeshaJayaweera@users.noreply.github.com';
const TIMEZONE = '+05:30';

function formatGitDate(dateStr, hour, minute, second) {
  const pad = (n) => n.toString().padStart(2, '0');
  return `${dateStr}T${pad(hour)}:${pad(minute)}:${pad(second)}${TIMEZONE}`;
}

function getCommitDate(dateStr, index, totalCommits, startH = 8, startM = 30, spanSec = 43200) {
  const startSec = startH * 3600 + startM * 60;
  const stepSec = Math.floor(spanSec / totalCommits);
  const currentTotalSec = startSec + index * stepSec;
  const h = Math.floor(currentTotalSec / 3600);
  const m = Math.floor((currentTotalSec % 3600) / 60);
  const s = currentTotalSec % 60;
  return formatGitDate(dateStr, h, m, s);
}

function ensureDir(dirPath) {
  if (!fs.existsSync(dirPath)) {
    fs.mkdirSync(dirPath, { recursive: true });
  }
}

function writeFile(filePath, content) {
  const absPath = path.resolve(filePath);
  ensureDir(path.dirname(absPath));
  fs.writeFileSync(absPath, content, 'utf8');
}

function appendFile(filePath, content) {
  const absPath = path.resolve(filePath);
  ensureDir(path.dirname(absPath));
  fs.appendFileSync(absPath, content, 'utf8');
}

function modifyFile(filePath, modifier) {
  const absPath = path.resolve(filePath);
  if (fs.existsSync(absPath)) {
    const prev = fs.readFileSync(absPath, 'utf8');
    const next = modifier(prev);
    fs.writeFileSync(absPath, next, 'utf8');
  } else {
    const next = modifier('');
    ensureDir(path.dirname(absPath));
    fs.writeFileSync(absPath, next, 'utf8');
  }
}

function executeCommit(message, dateIso) {
  execSync('git add -A', { stdio: 'pipe' });
  const status = execSync('git status --porcelain', { stdio: 'pipe' }).toString();
  if (!status.trim()) {
    // If no changes staged, add an update to the sync progress ledger so every single commit has real visible diff
    const touchPath = path.resolve('.git-milestone-ledger');
    fs.writeFileSync(touchPath, `${dateIso} | ${message}\n`, { flag: 'a' });
    execSync('git add .git-milestone-ledger', { stdio: 'pipe' });
  }

  const env = {
    ...process.env,
    GIT_AUTHOR_NAME: AUTHOR_NAME,
    GIT_AUTHOR_EMAIL: AUTHOR_EMAIL,
    GIT_AUTHOR_DATE: dateIso,
    GIT_COMMITTER_NAME: AUTHOR_NAME,
    GIT_COMMITTER_EMAIL: AUTHOR_EMAIL,
    GIT_COMMITTER_DATE: dateIso,
  };

  const escapedMsg = message.replace(/"/g, '\\"').replace(/\$/g, '\\$');
  execSync(`git commit -m "${escapedMsg}" --date="${dateIso}"`, {
    env,
    stdio: 'pipe',
  });
}

module.exports = {
  AUTHOR_NAME,
  AUTHOR_EMAIL,
  TIMEZONE,
  formatGitDate,
  getCommitDate,
  ensureDir,
  writeFile,
  appendFile,
  modifyFile,
  executeCommit,
};
