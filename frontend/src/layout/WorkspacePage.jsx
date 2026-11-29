import React from 'react';
import { Link } from 'react-router-dom';
import { ArrowRight, Plus } from 'lucide-react';

export default function WorkspacePage({
  title,
  description,
  children,
  demo = false,
  showCreate = true,
}) {
  return (
    <>
      <div className="breadcrumb">Workspace / {title}</div>
      <div className="page-heading">
        <div>
          <h1>{title}</h1>
          <p>{description}</p>
        </div>
        {demo ? (
          <Link className="primary" to="/register">
            Create account <ArrowRight size={16} />
          </Link>
        ) : (
          showCreate && (
            <Link className="primary" to="/workspace/monitors/new">
              <Plus size={16} /> Create monitor
            </Link>
          )
        )}
      </div>
      {children}
    </>
  );
}
