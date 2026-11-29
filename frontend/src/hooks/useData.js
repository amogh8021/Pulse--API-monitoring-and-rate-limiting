import { useEffect, useState } from 'react';
import { api } from '../api';

export default function useData(path, version = 0) {
  const [state, setState] = useState({});
  useEffect(() => {
    if (!path) return;
    let active = true;
    api(path)
      .then((data) => {
        if (active) setState({ data, path, version });
      })
      .catch((error) => {
        if (active) setState({ error, path, version });
      });
    return () => {
      active = false;
    };
  }, [path, version]);
  return state.path === path ? state : {};
}
