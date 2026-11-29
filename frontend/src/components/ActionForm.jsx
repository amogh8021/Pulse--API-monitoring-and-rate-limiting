import React, { useState } from 'react';

export default function ActionForm({ children, submit, label, reset = false }) {
  const [message, setMessage] = useState('');
  const [failed, setFailed] = useState(false);
  const [busy, setBusy] = useState(false);
  return (
    <form
      className="form"
      onSubmit={async (event) => {
        event.preventDefault();
        const form = event.currentTarget;
        setBusy(true);
        setMessage('');
        setFailed(false);
        try {
          await submit(Object.fromEntries(new FormData(form)));
          if (reset) form.reset();
          setMessage('Saved.');
        } catch (error) {
          setFailed(true);
          setMessage(error.message);
        } finally {
          setBusy(false);
        }
      }}
    >
      {children}
      <button className="primary" disabled={busy}>
        {busy ? 'Working…' : label}
      </button>
      {message && (
        <p className={failed ? 'error' : 'success'} role={failed ? 'alert' : 'status'}>
          {message}
        </p>
      )}
    </form>
  );
}
