import { test } from 'node:test';
import assert from 'node:assert/strict';
import { statusOf } from './metrics.js';
test('monitor status respects paused and confirmed incident states', () => {
  assert.equal(statusOf({ enabled: false, incidentOpen: true }), 'Paused');
  assert.equal(statusOf({ enabled: true, incidentOpen: true }), 'Down');
  assert.equal(statusOf({ enabled: true, outcome: 'SLOW_RESPONSE' }), 'Degraded');
  assert.equal(statusOf({ enabled: true, outcome: 'PASSED' }), 'Operational');
  assert.equal(statusOf({ enabled: true }), 'Pending');
});
