export function statusOf(monitor) {
  if (!monitor.enabled) return 'Paused';
  if (monitor.incidentOpen) return 'Down';
  if (!monitor.outcome) return 'Pending';
  return monitor.outcome === 'PASSED' ? 'Operational' : 'Degraded';
}
