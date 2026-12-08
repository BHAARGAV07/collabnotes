import {useEffect, useState} from 'react';
import {fetchBackendHealth} from '../services/healthService';

export function useBackendHealth() {
  const [state, setState] = useState({status: 'loading', message: 'Checking backend connection...'});

  useEffect(() => {
    let active = true;
    fetchBackendHealth()
      .then((health) => active && setState({status: 'connected', message: health.message}))
      .catch(() => active && setState({status: 'disconnected', message: 'Backend is unavailable'}));
    return () => { active = false; };
  }, []);

  return state;
}
