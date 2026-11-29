import React from 'react';
import { Moon, Sun } from 'lucide-react';

export default function ThemeToggle({ dark, toggle }) {
  const Icon = dark ? Sun : Moon;
  return (
    <button className="icon" onClick={toggle} aria-label={dark ? 'Use light theme' : 'Use dark theme'}>
      <Icon size={18} />
    </button>
  );
}
