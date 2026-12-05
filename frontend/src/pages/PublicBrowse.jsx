import React, { useEffect, useState } from 'react';
import { Link, useParams } from 'react-router-dom';
import { ArrowRight, BookOpen, PackageCheck, Search } from 'lucide-react';
import { itemApi, messageFromError } from '../services/api';

export default function PublicBrowse() {
  const { type } = useParams();
  const reportType = type === 'found' ? 'found-items' : 'lost-items';
  const [rows, setRows] = useState([]);
  const [keyword, setKeyword] = useState('');
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    let active = true;
    setLoading(true);
    itemApi(reportType).list({ keyword: keyword || undefined, page: 0, size: 24, sortBy: 'createdAt', direction: 'desc' })
      .then(result => { if (active) { setRows(result.content || []); setError(''); } })
      .catch(err => active && setError(messageFromError(err)))
      .finally(() => active && setLoading(false));
    return () => { active = false; };
  }, [reportType, keyword]);

  const title = type === 'found' ? 'Found items' : 'Lost items';
  return <main className="public-page">
    <header className="public-header"><Link className="brand" to="/"><span className="brand-icon"><BookOpen size={22}/></span><span>Campus<span className="brand-light">Connect</span><small>CAMPUS LOST &amp; FOUND</small></span></Link><nav><Link to="/browse/lost">Lost items</Link><Link to="/browse/found">Found items</Link><Link className="button secondary" to="/login">Sign in</Link><Link className="button primary" to="/register">Join CampusConnect</Link></nav></header>
    <section className="public-hero"><span>THE CAMPUS LOST &amp; FOUND BOARD</span><h1>Find what matters.<br/>Help it find its way home.</h1><p>Search recently reported belongings across campus. Sign in to submit a report or claim a found item.</p><div><Link className="button primary" to="/browse/lost">Browse lost items <ArrowRight size={16}/></Link><Link className="button secondary" to="/browse/found">Browse found items</Link></div></section>
    <section className="public-catalog"><header className="portal-heading"><div><span>COMMUNITY REPORTS</span><h2>{title}</h2><p>Public details help connect owners with items while private verification information stays protected.</p></div><label className="public-search"><Search size={17}/><input value={keyword} onChange={e => setKeyword(e.target.value)} placeholder="Search reports"/></label></header>
      {error && <div className="auth-error">{error}</div>}
      {loading ? <div className="portal-loading">Loading reports…</div> : rows.length ? <div className="item-grid">{rows.map(item => <article className="item-card" key={item.id}>{item.photoUrl ? <img src={item.photoUrl} alt="Reported item"/> : <div className="item-placeholder"><PackageCheck size={28}/></div>}<div className="item-card-body"><div className="item-card-top"><span className="category-chip">{item.category}</span><span className="status-badge">{item.reportStatus}</span></div><h3>{item.itemName}</h3><p>{item.description}</p><div className="item-meta"><span>{item.location}</span><time>{item.eventDate}</time></div><Link className="text-action" to="/login">Sign in to follow up <ArrowRight size={15}/></Link></div></article>)}</div> : <div className="portal-empty"><PackageCheck size={24}/><p>No reports match your search.</p></div>}
    </section>
    <footer className="public-footer"><span>CampusConnect · Lost &amp; Found</span><Link to="/register">Create a student account</Link></footer>
  </main>;
}

