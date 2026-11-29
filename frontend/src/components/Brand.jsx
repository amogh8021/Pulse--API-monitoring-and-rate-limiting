import React from 'react';
import { Link } from 'react-router-dom';
import { Activity } from 'lucide-react';

export default function Brand() {
  return (
    <Link className="brand" to="/">
      <span>
        <Activity size={21} />
      </span>
      Pulse
    </Link>
  );
}
