import { useEffect, useState } from 'react';

export default function useTheme() {
  const [dark, setDark] = useState(() => (localStorage.getItem('pulse-theme') || 'dark') === 'dark');

  useEffect(() => {
    const theme = dark ? 'dark' : 'light';
    document.documentElement.dataset.theme = theme;
    localStorage.setItem('pulse-theme', theme);
  }, [dark]);

  return { dark, toggle: () => setDark((current) => !current) };
}
