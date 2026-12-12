import { useState } from 'react';
import './featureditems.css';
import featuredItemsData from './featureditems.json';

const { categories, settings } = featuredItemsData;

const CATEGORY_MARKS = {
  turfs: <><circle cx="20" cy="20" r="16" /><path d="m20 12 6 4-2 7h-8l-2-7 6-4Zm0 0V4m6 12 8-3M24 23l5 8m-13-8-5 8m-2-18 7 4" /></>,
  dining: <><circle cx="25" cy="21" r="13" /><circle cx="25" cy="21" r="9" /><path d="M6 4v11m-3-11v7m6-7v7M3 11h6m-3 0v25m17-32v32m0-31c5 4 5 10 0 13" /></>,
  events: <><rect x="5" y="9" width="30" height="26" rx="3" /><path d="M5 17h30M13 5v8m14-8v8m-15 10h5m5 0h5m-15 7h5m5 0h5" /></>,
  activities: <><circle cx="25" cy="7" r="3" /><path d="m22 12-6 7 7 5 5-7 6 3m-18-1-7 2-5 8m12-5-4 9 6 2m4-11 7 8m-7-11-7-2" /></>
};

function CategoryMark({ category, small = false, tab = false, active = false }) {
  return (
    <span className={`fi-mark${small ? ' fi-mark-small' : ''}`} style={tab ? { width: 18, height: 18, flexBasis: 18, color: active ? '#fff' : undefined } : undefined} aria-hidden="true">
      <svg viewBox="0 0 40 40">{CATEGORY_MARKS[category] || CATEGORY_MARKS.turfs}</svg>
    </span>
  );
}

export default function FeaturedItems() {
  const [activeCategory, setActiveCategory] = useState('turfs');
  const [items, setItems] = useState(featuredItemsData.items);
  const [featured, setFeatured] = useState(featuredItemsData.featured);
  const [search, setSearch] = useState('');
  const [itemsShown, setItemsShown] = useState(settings.itemsShown);
  const [fillEmptySlots, setFillEmptySlots] = useState(settings.fillEmptySlots);
  const [previewMode, setPreviewMode] = useState(settings.previewMode);
  const [editingItem, setEditingItem] = useState(null);
  const [notice, setNotice] = useState('');
  const [undoRemoval, setUndoRemoval] = useState(null);

  const category = categories.find((entry) => entry.id === activeCategory) ?? categories[0];
  const categoryItems = items.filter((item) => item.category === activeCategory);
  const featuredItems = featured[activeCategory]
    .map((id) => categoryItems.find((item) => item.id === id))
    .filter(Boolean);
  const selectedIds = featured[activeCategory];
  const query = search.trim().toLowerCase();
  const availableItems = categoryItems.filter((item) =>
    !selectedIds.includes(item.id) &&
    (!query || `${item.name} ${item.vendor}`.toLowerCase().includes(query))
  );

  const addItem = (itemId) => {
    if (featured[activeCategory].length >= 6) {
      setNotice('This section is full. Remove an item before adding another.');
      return;
    }
    setUndoRemoval(null);
    setFeatured((current) => ({
      ...current,
      [activeCategory]: [...current[activeCategory], itemId]
    }));
    setNotice('Listing added to featured items.');
  };

  const removeItem = (itemId) => {
    const index = featured[activeCategory].indexOf(itemId);
    setUndoRemoval(index === -1 ? null : { category: activeCategory, itemId, index });
    setFeatured((current) => ({
      ...current,
      [activeCategory]: current[activeCategory].filter((id) => id !== itemId)
    }));
    setNotice('Listing removed from featured items.');
  };

  const undoRemove = () => {
    if (!undoRemoval) return;
    const { category: removedCategory, itemId, index } = undoRemoval;
    setFeatured((current) => {
      const currentItems = current[removedCategory];
      if (currentItems.includes(itemId) || currentItems.length >= 6) return current;
      const restoredItems = [...currentItems];
      restoredItems.splice(Math.min(index, restoredItems.length), 0, itemId);
      return { ...current, [removedCategory]: restoredItems };
    });
    setUndoRemoval(null);
    setNotice('Listing restored to featured items.');
  };

  const saveItem = (event) => {
    event.preventDefault();
    const formData = new FormData(event.currentTarget);
    const name = String(formData.get('name') || '').trim();
    const badge = String(formData.get('badge') || '').trim();
    if (!name || !badge) {
      setNotice('Listing name and customer badge cannot be blank.');
      return;
    }

    setItems((current) => current.map((item) => item.id === editingItem.id
      ? { ...item, name, badge }
      : item));
    setEditingItem(null);
    setUndoRemoval(null);
    setNotice('Featured listing updated.');
  };

  const selectedPreviewItems = selectedIds.map((id) => categoryItems.find((item) => item.id === id)).filter(Boolean);
  const recommendedItems = categoryItems
    .filter((item) => !selectedIds.includes(item.id))
    .sort((first, second) => Number(second.rating) - Number(first.rating));
  const previewItems = (!fillEmptySlots || selectedPreviewItems.length >= itemsShown
    ? selectedPreviewItems
    : [...selectedPreviewItems, ...recommendedItems]).slice(0, itemsShown);

  return (
    <div className="fi-layout">
      <main className="fi-content">
        <h1>Featured Items</h1>
        <p className="fi-intro">Curate top-performing and sponsored listings for each section of the home screen.</p>

        <div className="fi-workspace">
            <section className="fi-left-column" aria-label={`${category.label} featured listings`}>
              <div className="fi-category-tabs" role="tablist" aria-label="Featured item categories">
                {categories.map((entry) => (
                  <button
                    type="button"
                    role="tab"
                    aria-selected={activeCategory === entry.id}
                    key={entry.id}
                    className={`fi-category-tab${activeCategory === entry.id ? ' is-active' : ''}`}
                    onClick={() => { setActiveCategory(entry.id); setSearch(''); setNotice(''); setUndoRemoval(null); }}
                  >
                    <CategoryMark category={entry.id} tab active={activeCategory === entry.id} />
                    <strong>{entry.label} {featured[entry.id].length}/6</strong>
                  </button>
                ))}
              </div>

              <section className="fi-featured-panel">
                <h2>Featured {category.label.toLowerCase()}</h2>
                <p className="fi-panel-description">{featuredItems.length} of 6 curated slots used. Curated items always come first, in this order.</p>
                <div className="fi-featured-list">
                  {featuredItems.length ? featuredItems.map((item) => (
                    <article className="fi-featured-card" key={item.id}>
                      <CategoryMark category={activeCategory} />
                      <div className="fi-featured-info">
                        <h3>{item.name}</h3>
                        <p>{item.vendor} <span className="fi-rating">★ {item.rating}</span></p>
                        <div className="fi-badges">
                          {item.badge && <span className={`fi-badge fi-badge-${item.badge.toLowerCase().replace(/\s+/g, '-')}`}>{item.badge}</span>}
                          {item.status && <span className={`fi-status fi-status-${item.status.toLowerCase()}`}>{item.status}</span>}
                          {item.dates && <span className="fi-meta">{item.dates} · {item.price}</span>}
                        </div>
                      </div>
                      <div className="fi-card-actions">
                        <button type="button" className="fi-button" onClick={() => setEditingItem(item)}>Edit</button>
                        <button type="button" className="fi-button fi-button-remove" onClick={() => removeItem(item.id)}>Remove</button>
                      </div>
                    </article>
                  )) : (
                    <div className="fi-empty">No featured listings yet. Add one from the available listings below.</div>
                  )}
                </div>

                <label className="fi-list-search">
                  <span className="fi-visually-hidden">Search available listings</span>
                  <input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search listings to add" />
                  {search && <button type="button" aria-label="Clear search" onClick={() => setSearch('')}>×</button>}
                </label>

                <div className="fi-available-list">
                  {availableItems.length ? availableItems.map((item) => (
                    <article className="fi-available-card" key={item.id}>
                      <div>
                        <h3>{item.name}</h3>
                        <p>{item.vendor} <span className="fi-rating">★ {item.rating}</span>{item.bookings ? ` · ${item.bookings}` : ''}</p>
                      </div>
                      <button
                        type="button"
                        className="fi-button fi-button-add"
                        onClick={() => addItem(item.id)}
                        disabled={featured[activeCategory].length >= 6}
                      >
                        ADD
                      </button>
                    </article>
                  )) : <p className="fi-no-results">{search ? 'No matching listings found.' : 'All available listings are already featured.'}</p>}
                </div>
              </section>
            </section>

            <aside className="fi-right-column">
              <section className="fi-settings-card">
                <h2>List settings</h2>
                <div className="fi-settings-controls">
                  <label>
                    <span>Items shown to customers</span>
                    <select value={itemsShown} onChange={(event) => setItemsShown(Number(event.target.value))}>
                      {Array.from({ length: 20 }, (_, index) => index + 1).map((number) => (
                        <option key={number} value={number}>{number}</option>
                      ))}
                    </select>
                  </label>
                  <label className="fi-toggle-label">
                    <span>Fill empty slots</span>
                    <span className="fi-toggle">
                      <span className="fi-toggle-text">With top performers</span>
                      <input type="checkbox" checked={fillEmptySlots} onChange={(event) => setFillEmptySlots(event.target.checked)} />
                      <span className="fi-toggle-track" />
                    </span>
                  </label>
                </div>
              </section>

              <section className="fi-preview-card">
                <div className="fi-preview-heading">
                  <h2>Customer preview</h2>
                  <div className="fi-preview-switch" role="group" aria-label="Preview device">
                    {['App', 'Web'].map((mode) => (
                      <button type="button" key={mode} className={previewMode === mode ? 'is-active' : ''} onClick={() => setPreviewMode(mode)}>{mode}</button>
                    ))}
                  </div>
                </div>
                <div className={`fi-device fi-device-${previewMode.toLowerCase()}`}>
                  <div className="fi-preview-items">
                    {previewItems.length ? previewItems.map((item, index) => {
                      const badge = selectedIds.includes(item.id)
                        ? item.badge || (index === 0 ? 'Featured' : 'Top rated')
                        : 'Top rated';
                      return (
                        <article className="fi-preview-item" key={item.id}>
                          <CategoryMark category={activeCategory} small />
                          <div>
                            <h3>{item.name}</h3>
                            <p>{item.vendor.split(' · ').slice(-1)[0]} <span className="fi-rating">★ {item.rating}</span></p>
                            <span className={`fi-badge fi-badge-${badge.toLowerCase().replace(/\s+/g, '-')}`}>
                              {badge}
                            </span>
                          </div>
                        </article>
                      );
                    }) : <p className="fi-preview-empty">Add listings to see the customer preview.</p>}
                  </div>
                </div>
                <p className="fi-preview-count">Showing {previewItems.length} of {itemsShown} customer slots</p>
              </section>
            </aside>
        </div>
        {notice && (
          <div className="fi-toast" role="status">
            <span>{notice}</span>
            {undoRemoval && (
              <button type="button" className="fi-toast-undo" onClick={undoRemove}>Undo</button>
            )}
            <button type="button" aria-label="Dismiss message" onClick={() => { setNotice(''); setUndoRemoval(null); }}>×</button>
          </div>
        )}
      </main>

      {editingItem && (
        <div className="fi-modal-backdrop" role="presentation" onMouseDown={(event) => {
          if (event.target === event.currentTarget) setEditingItem(null);
        }}>
          <section className="fi-modal" role="dialog" aria-modal="true" aria-labelledby="fi-edit-title">
            <h2 id="fi-edit-title">Edit featured listing</h2>
            <form onSubmit={saveItem}>
              <label>Listing name<input name="name" defaultValue={editingItem.name} required maxLength={70} /></label>
              <label>Customer badge<input name="badge" defaultValue={editingItem.badge || 'Featured'} required maxLength={24} /></label>
              <div className="fi-modal-actions">
                <button type="button" className="fi-button" onClick={() => setEditingItem(null)}>Cancel</button>
                <button type="submit" className="fi-button fi-button-save">Save changes</button>
              </div>
            </form>
          </section>
        </div>
      )}
    </div>
  );
}
