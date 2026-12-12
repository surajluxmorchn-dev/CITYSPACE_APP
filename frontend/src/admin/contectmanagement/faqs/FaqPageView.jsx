// export default function FaqPageView({
//   activeTab, apiState, categories, categoryCount, categoryLabel, categoryName,
//   expandedPreview, filteredFaqs, notice, previewAudience, previewFaqs,
//   search, selectedCategory, setActiveTab, setAskingQuestion, setAudience,
//   setCategoryName, setExpandedPreview, setPreviewAudience, setSearch,
//   setSelectedCategory, setStatus, status, audience, onAddCategory, onAddFaq,
//   onDeleteFaq, onDismissNotice, onEditFaq, onUndoDelete, undoRemoval
// }) {
//   return (
//     <main className="faq-page">
//       <header className="faq-heading">
//         <div className="faq-breadcrumb">Content Management › FAQs</div>
//         <div className="faq-title-row">
//           <div>
//             <h1>FAQs</h1>
//             <p>Frequently asked questions and help content for customers and vendors.</p>
//           </div>
//           {apiState === 'loading' && <span className="faq-api-state">Connecting to FAQ API…</span>}
//           {apiState === 'connected' && <span className="faq-api-state is-connected">Backend connected</span>}
//         </div>
//         <nav className="faq-tabs" aria-label="FAQ views">
//           <button type="button" className={activeTab === 'manage' ? 'is-active' : ''} onClick={() => setActiveTab('manage')}>Manage</button>
//           <button type="button" className={activeTab === 'preview' ? 'is-active' : ''} onClick={() => setActiveTab('preview')}>Help center preview</button>
//         </nav>
//       </header>

//       {apiState === 'demo' && (
//         <p className="faq-demo-notice">
//           FAQ API is not available yet. This sample uses faqs.json; editing that file reloads the screen with updated data. Changes made here stay in this browser session.
//         </p>
//       )}

//       <div className="faq-workspace">
//         <aside className="faq-category-panel" aria-label="FAQ categories">
//           <button type="button" className={`faq-category${selectedCategory === 'all' ? ' is-selected' : ''}`} onClick={() => setSelectedCategory('all')}>
//             <span>All</span><strong>{categoryCount('all')}</strong>
//           </button>
//           {categories.map((category) => (
//             <button type="button" key={category.id} className={`faq-category${selectedCategory === category.id ? ' is-selected' : ''}`} onClick={() => setSelectedCategory(category.id)}>
//               <span>{category.name}</span><strong>{categoryCount(category.id)}</strong>
//             </button>
//           ))}
//           {activeTab === 'manage' && (
//             <form className="faq-add-category" onSubmit={onAddCategory}>
//               <input aria-label="New category name" value={categoryName} onChange={(event) => setCategoryName(event.target.value)} placeholder="New category" maxLength={40} />
//               <button type="submit" disabled={!categoryName.trim()}>Add</button>
//             </form>
//           )}
//         </aside>

//         <section className="faq-main-panel">
//           {activeTab === 'manage' ? (
//             <>
//               <div className="faq-list-toolbar">
//                 <label className="faq-search">
//                   <span className="faq-sr-only">Search questions and answers</span>
//                   <input value={search} onChange={(event) => setSearch(event.target.value)} placeholder="Search questions and answers" />
//                 </label>
//                 <label className="faq-filter">
//                   <span className="faq-sr-only">Filter by audience</span>
//                   <select value={audience} onChange={(event) => setAudience(event.target.value)}>
//                     <option>All audiences</option><option>Customers</option><option>Vendors</option>
//                   </select>
//                 </label>
//                 <label className="faq-filter">
//                   <span className="faq-sr-only">Filter by status</span>
//                   <select value={status} onChange={(event) => setStatus(event.target.value)}>
//                     <option>All statuses</option><option>Published</option><option>Draft</option>
//                   </select>
//                 </label>
//                 <button type="button" className="faq-primary-button" onClick={onAddFaq}>+ Add FAQ</button>
//               </div>
//               <div className="faq-results" aria-live="polite">
//                 {filteredFaqs.length ? filteredFaqs.map((faq) => (
//                   <article className="faq-record" key={faq.id}>
//                     <div className="faq-record-copy">
//                       <h2>{faq.question}</h2>
//                       <p>{faq.answer}</p>
//                       <div className="faq-meta">
//                         <span className={`faq-status faq-status-${faq.status.toLowerCase()}`}>{faq.status}</span>
//                         <span>{categoryLabel(faq.categoryId)}</span>
//                         <span>{faq.audience}</span>
//                         <span>{Number(faq.views || 0).toLocaleString()} views · {Number(faq.helpfulPercent || 0)}% found it helpful</span>
//                       </div>
//                     </div>
//                     <div className="faq-record-actions">
//                       <button type="button" onClick={() => onEditFaq(faq)}>Edit</button>
//                       <button type="button" className="faq-delete-button" onClick={() => onDeleteFaq(faq)}>Delete</button>
//                     </div>
//                   </article>
//                 )) : <div className="faq-empty">No FAQs match your filters.</div>}
//               </div>
//             </>
//           ) : (
//             <section className="faq-help-preview">
//               <div className="faq-preview-header">
//                 <div>
//                   <span className="faq-eyebrow">CITYSPACE HELP CENTER</span>
//                   <h2>How can we help you?</h2>
//                   <p>Browse answers to the most common questions.</p>
//                 </div>
//                 <div className="faq-preview-actions">
//                   <label className="faq-filter">
//                     <span className="faq-sr-only">Choose help center audience</span>
//                     <select value={previewAudience} onChange={(event) => { setPreviewAudience(event.target.value); setExpandedPreview(null); }}>
//                       <option>Customers</option><option>Vendors</option>
//                     </select>
//                   </label>
//                   <button type="button" className="faq-primary-button" onClick={() => setAskingQuestion(true)}>Ask a question</button>
//                 </div>
//               </div>
//               <div className="faq-preview-category">{selectedCategory === 'all' ? 'All topics' : categoryLabel(selectedCategory)}</div>
//               <div className="faq-preview-list">
//                 {previewFaqs.length ? previewFaqs.map((faq) => (
//                   <article className="faq-preview-row" key={faq.id}>
//                     <button type="button" aria-expanded={expandedPreview === faq.id} onClick={() => setExpandedPreview((current) => current === faq.id ? null : faq.id)}>
//                       <span>{faq.question}</span><span aria-hidden="true">{expandedPreview === faq.id ? '−' : '+'}</span>
//                     </button>
//                     {expandedPreview === faq.id && <p>{faq.answer}</p>}
//                   </article>
//                 )) : <div className="faq-empty">No published FAQs for this audience and category.</div>}
//               </div>
//             </section>
//           )}
//         </section>
//       </div>

//       {notice && (
//         <div className="faq-toast" role="status">
//           <span>{notice}</span>
//           {undoRemoval && <button type="button" className="faq-undo-button" onClick={onUndoDelete}>Undo</button>}
//           <button type="button" aria-label="Dismiss message" onClick={onDismissNotice}>×</button>
//         </div>
//       )}
//     </main>
//   );
// }



export default function FaqPageView({
  activeTab,
  apiState,
  categories,
  categoryCount,
  categoryLabel,
  categoryName,
  expandedPreview,
  filteredFaqs,
  notice,
  previewAudience,
  previewFaqs,
  search,
  selectedCategory,
  setActiveTab,
  setAskingQuestion,
  setAudience,
  setCategoryName,
  setExpandedPreview,
  setPreviewAudience,
  setSearch,
  setSelectedCategory,
  setStatus,
  status,
  audience,
  onAddCategory,
  onAddFaq,
  onDeleteFaq,
  onDismissNotice,
  onEditFaq,
  onUndoDelete,
  undoRemoval,
  onRetry,
  loading = false,
}) {
  return (
    <main className="faq-page">
      {/* HEADER */}
      <header className="faq-heading">
        <div className="faq-breadcrumb">
          Content Management › FAQs
        </div>

        <div className="faq-title-row">
          <div>
            <h1>FAQs</h1>
            <p>
              Frequently asked questions and help content
              for customers and vendors.
            </p>
          </div>

          {apiState === "loading" && (
            <span className="faq-api-state">
              Connecting to FAQ API…
            </span>
          )}

          {apiState === "connected" && (
            <span className="faq-api-state is-connected">
              Backend connected
            </span>
          )}

          {apiState === "error" && (
            <span className="faq-api-state">
              Backend connection failed
            </span>
          )}
        </div>

        <nav className="faq-tabs" aria-label="FAQ views">
          <button
            type="button"
            className={
              activeTab === "manage" ? "is-active" : ""
            }
            onClick={() => setActiveTab("manage")}
          >
            Manage
          </button>

          <button
            type="button"
            className={
              activeTab === "preview" ? "is-active" : ""
            }
            onClick={() => setActiveTab("preview")}
          >
            Help center preview
          </button>
        </nav>
      </header>

      {/* API ERROR */}
      {apiState === "error" && (
        <div className="faq-demo-notice">
          <p>
            Unable to load FAQ data from the backend.
            Please check your API connection.
          </p>

          {onRetry && (
            <button
              type="button"
              className="faq-primary-button"
              onClick={onRetry}
              disabled={loading}
            >
              {loading ? "Retrying..." : "Retry API"}
            </button>
          )}
        </div>
      )}

      {/* MAIN WORKSPACE */}
      <div className="faq-workspace">
        {/* CATEGORY PANEL */}
        <aside
          className="faq-category-panel"
          aria-label="FAQ categories"
        >
          <button
            type="button"
            className={`faq-category ${
              selectedCategory === "all" ? "is-selected" : ""
            }`}
            onClick={() => setSelectedCategory("all")}
          >
            <span>All</span>
            <strong>{categoryCount("all")}</strong>
          </button>

          {categories.map((category) => (
            <button
              type="button"
              key={category.id}
              className={`faq-category ${
                String(selectedCategory) === String(category.id)
                  ? "is-selected"
                  : ""
              }`}
              onClick={() => setSelectedCategory(category.id)}
            >
              <span>{category.name}</span>
              <strong>{categoryCount(category.id)}</strong>
            </button>
          ))}

          {/* CREATE CATEGORY */}
          {activeTab === "manage" && apiState === "connected" && (
            <form
              className="faq-add-category"
              onSubmit={onAddCategory}
            >
              <input
                aria-label="New category name"
                value={categoryName}
                onChange={(event) =>
                  setCategoryName(event.target.value)
                }
                placeholder="New category"
                maxLength={40}
                required
              />

              <button
                type="submit"
                disabled={!categoryName.trim() || loading}
              >
                {loading ? "Adding..." : "Add"}
              </button>
            </form>
          )}
        </aside>

        {/* MAIN CONTENT */}
        <section className="faq-main-panel">
          {apiState === "loading" ? (
            <div className="faq-empty">
              Loading FAQs from backend...
            </div>
          ) : apiState === "error" ? (
            <div className="faq-empty">
              FAQ data is unavailable.
              Please reconnect to the backend.
            </div>
          ) : activeTab === "manage" ? (
            <>
              {/* TOOLBAR */}
              <div className="faq-list-toolbar">
                <label className="faq-search">
                  <span className="faq-sr-only">
                    Search questions and answers
                  </span>

                  <input
                    value={search}
                    onChange={(event) =>
                      setSearch(event.target.value)
                    }
                    placeholder="Search questions and answers"
                  />
                </label>

                <label className="faq-filter">
                  <span className="faq-sr-only">
                    Filter by audience
                  </span>

                  <select
                    value={audience}
                    onChange={(event) =>
                      setAudience(event.target.value)
                    }
                  >
                    <option>All audiences</option>
                    <option>Customers</option>
                    <option>Vendors</option>
                  </select>
                </label>

                <label className="faq-filter">
                  <span className="faq-sr-only">
                    Filter by status
                  </span>

                  <select
                    value={status}
                    onChange={(event) =>
                      setStatus(event.target.value)
                    }
                  >
                    <option>All statuses</option>
                    <option>Published</option>
                    <option>Draft</option>
                  </select>
                </label>

                <button
                  type="button"
                  className="faq-primary-button"
                  onClick={onAddFaq}
                  disabled={!categories.length}
                >
                  + Add FAQ
                </button>
              </div>

              {/* FAQ RESULTS */}
              <div className="faq-results" aria-live="polite">
                {filteredFaqs.length ? (
                  filteredFaqs.map((faq) => (
                    <article
                      className="faq-record"
                      key={faq.id}
                    >
                      <div className="faq-record-copy">
                        <h2>{faq.question}</h2>

                        <p>{faq.answer}</p>

                        <div className="faq-meta">
                          <span
                            className={`faq-status faq-status-${String(
                              faq.status || "Draft"
                            ).toLowerCase()}`}
                          >
                            {faq.status || "Draft"}
                          </span>

                          <span>
                            {categoryLabel(faq.categoryId)}
                          </span>

                          <span>
                            {faq.audience || "Customers"}
                          </span>

                          <span>
                            {Number(faq.views || 0).toLocaleString()}
                            {" "}views ·{" "}
                            {Number(faq.helpfulPercent || 0)}%
                            {" "}found it helpful
                          </span>
                        </div>
                      </div>

                      <div className="faq-record-actions">
                        <button
                          type="button"
                          onClick={() => onEditFaq(faq)}
                        >
                          Edit
                        </button>

                        <button
                          type="button"
                          className="faq-delete-button"
                          onClick={() => onDeleteFaq(faq)}
                        >
                          Delete
                        </button>
                      </div>
                    </article>
                  ))
                ) : (
                  <div className="faq-empty">
                    No FAQs match your filters.
                  </div>
                )}
              </div>
            </>
          ) : (
            /* HELP CENTER PREVIEW */
            <section className="faq-help-preview">
              <div className="faq-preview-header">
                <div>
                  <span className="faq-eyebrow">
                    CITYSPACE HELP CENTER
                  </span>

                  <h2>How can we help you?</h2>

                  <p>
                    Browse answers to the most common questions.
                  </p>
                </div>

                <div className="faq-preview-actions">
                  <label className="faq-filter">
                    <span className="faq-sr-only">
                      Choose help center audience
                    </span>

                    <select
                      value={previewAudience}
                      onChange={(event) => {
                        setPreviewAudience(event.target.value);
                        setExpandedPreview(null);
                      }}
                    >
                      <option>Customers</option>
                      <option>Vendors</option>
                    </select>
                  </label>

                  <button
                    type="button"
                    className="faq-primary-button"
                    onClick={() => setAskingQuestion(true)}
                  >
                    Ask a question
                  </button>
                </div>
              </div>

              <div className="faq-preview-category">
                {selectedCategory === "all"
                  ? "All topics"
                  : categoryLabel(selectedCategory)}
              </div>

              <div className="faq-preview-list">
                {previewFaqs.length ? (
                  previewFaqs.map((faq) => (
                    <article
                      className="faq-preview-row"
                      key={faq.id}
                    >
                      <button
                        type="button"
                        aria-expanded={
                          expandedPreview === faq.id
                        }
                        onClick={() =>
                          setExpandedPreview((current) =>
                            current === faq.id
                              ? null
                              : faq.id
                          )
                        }
                      >
                        <span>{faq.question}</span>

                        <span aria-hidden="true">
                          {expandedPreview === faq.id
                            ? "−"
                            : "+"}
                        </span>
                      </button>

                      {expandedPreview === faq.id && (
                        <p>{faq.answer}</p>
                      )}
                    </article>
                  ))
                ) : (
                  <div className="faq-empty">
                    No published FAQs for this audience
                    and category.
                  </div>
                )}
              </div>
            </section>
          )}
        </section>
      </div>

      {/* NOTIFICATION */}
      {notice && (
        <div className="faq-toast" role="status">
          <span>{notice}</span>

          {undoRemoval && (
            <button
              type="button"
              className="faq-undo-button"
              onClick={onUndoDelete}
              disabled={loading}
            >
              Undo
            </button>
          )}

          <button
            type="button"
            aria-label="Dismiss message"
            onClick={onDismissNotice}
          >
            
          </button>
        </div>
      )}
    </main>
  );
}
