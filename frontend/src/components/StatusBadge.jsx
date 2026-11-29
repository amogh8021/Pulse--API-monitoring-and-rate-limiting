import React from 'react';

export default function StatusBadge({ label }) {
  return (
    <span className={'badge ' + label.toLowerCase()}>
      <i />
      {label}
    </span>
  );
}
