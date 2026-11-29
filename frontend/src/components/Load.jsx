import React from 'react';

export default function Load({ state, children }) {
  if (state.error)
    return (
      <p className="error" role="alert">
        {state.error.message}
      </p>
    );
  if (state.data === undefined)
    return (
      <p role="status" className="empty">
        Loading…
      </p>
    );
  return children(state.data);
}
