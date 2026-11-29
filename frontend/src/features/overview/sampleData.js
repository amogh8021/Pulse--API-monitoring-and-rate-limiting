export const sampleMonitors = [
  ['Books API', 'Bookstore', 'api.bookstore.example/books', 'PASSED', 142],
  ['Orders API', 'Bookstore', 'api.bookstore.example/orders', 'PASSED', 210],
  ['Payments API', 'Commerce', 'pay.example/health', 'TIMEOUT', 5001],
  ['Authentication API', 'Identity', 'auth.example/health', 'SLOW_RESPONSE', 820],
  ['Search API', 'Bookstore', 'api.bookstore.example/search', 'PASSED', 92],
].map(([name, application, url, outcome, durationMs], index) => ({
  id: index + 1,
  name,
  application,
  url: 'https://' + url,
  enabled: true,
  outcome,
  durationMs,
  applicationId: 1,
  incidentOpen: outcome === 'TIMEOUT',
}));
export const sampleLatency = [
  180, 154, 205, 182, 147, 162, 218, 182, 230, 206, 310, 245, 220, 275, 240, 248,
];
