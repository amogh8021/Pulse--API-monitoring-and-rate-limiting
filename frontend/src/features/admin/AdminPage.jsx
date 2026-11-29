import React from 'react';
import { useOutletContext } from 'react-router-dom';
import Load from '../../components/Load';
import AdminAccounts from './AdminAccounts';

export default function AdminPage() {
  const { profile } = useOutletContext();
  return (
    <Load state={profile}>
      {(user) => (user.role === 'ADMIN' ? <AdminAccounts /> : <p>Administrator access required.</p>)}
    </Load>
  );
}
