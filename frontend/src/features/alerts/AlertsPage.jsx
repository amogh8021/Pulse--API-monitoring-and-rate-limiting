import React, { useState } from 'react';
import { api } from '../../api';
import { useOutletContext } from 'react-router-dom';
import useData from '../../hooks/useData.js';
import Load from '../../components/Load.jsx';
import ActionForm from '../../components/ActionForm.jsx';

export default function AlertsPage() {
  const { version, refresh } = useOutletContext();
  const [before, setBefore] = useState('');
  const feed = useData('/notifications' + (before ? '?before=' + before : ''), version);
  return (
    <section className="panel pad">
      <h2>Notification inbox</h2>
      <Load state={feed}>
        {(items) => (
          <>
            {items.length ? (
              items.map((item) => (
                <div className="list-item" key={item.id}>
                  <b>
                    Incident #{item.incidentId} · {item.event.toLowerCase()}
                  </b>
                  <p>{new Date(item.createdAt).toLocaleString()}</p>
                  {item.readAt ? (
                    <small>Read</small>
                  ) : (
                    <ActionForm
                      label="Mark read"
                      submit={async () => {
                        await api('/notifications/' + item.id + '/read', 'PATCH');
                        refresh();
                      }}
                    />
                  )}
                </div>
              ))
            ) : (
              <p className="empty">No notifications on this page.</p>
            )}
            <div className="actions">
              {before && (
                <button className="button" onClick={() => setBefore('')}>
                  Newest
                </button>
              )}
              {items.length === 50 && (
                <button className="button" onClick={() => setBefore(items.at(-1).id)}>
                  Older
                </button>
              )}
            </div>
          </>
        )}
      </Load>
    </section>
  );
}
