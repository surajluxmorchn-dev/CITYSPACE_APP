// function Dialog({ labelledBy, onClose, children, className = '' }) {
//   return (
//     <div className="faq-modal-backdrop" role="presentation" onMouseDown={(event) => {
//       if (event.target === event.currentTarget) onClose();
//     }}>
//       <section className={`faq-modal ${className}`.trim()} role="dialog" aria-modal="true" aria-labelledby={labelledBy}>
//         {children}
//       </section>
//     </div>
//   );
// }

// export function FaqEditorDialog({ faq, categories, isEditing, onClose, onSubmit }) {
//   return (
//     <Dialog labelledBy="faq-edit-heading" onClose={onClose}>
//       <h2 id="faq-edit-heading">{isEditing ? 'Edit FAQ' : 'Add FAQ'}</h2>
//       <form onSubmit={onSubmit}>
//         <label>Question<input name="question" defaultValue={faq.question || ''} required maxLength={180} /></label>
//         <label>Answer<textarea name="answer" defaultValue={faq.answer || ''} required rows={5} maxLength={2000} /></label>
//         <div className="faq-form-grid">
//           <label>Category<select name="categoryId" defaultValue={faq.categoryId || categories[0]?.id} required>{categories.map((category) => <option key={category.id} value={category.id}>{category.name}</option>)}</select></label>
//           <label>Audience<select name="audience" defaultValue={faq.audience || 'Customers'}><option>Customers</option><option>Vendors</option></select></label>
//           <label>Status<select name="status" defaultValue={faq.status || 'Draft'}><option>Draft</option><option>Published</option></select></label>
//         </div>
//         <div className="faq-modal-actions">
//           <button type="button" className="faq-secondary-button" onClick={onClose}>Cancel</button>
//           <button type="submit" className="faq-primary-button">Save FAQ</button>
//         </div>
//       </form>
//     </Dialog>
//   );
// }

// export function FaqDeleteDialog({ faq, onCancel, onConfirm }) {
//   return (
//     <Dialog labelledBy="faq-delete-heading" onClose={onCancel} className="faq-confirm-modal">
//       <h2 id="faq-delete-heading">Delete this FAQ?</h2>
//       <p>Remove “{faq.question}”? You can undo this from the confirmation message.</p>
//       <div className="faq-modal-actions">
//         <button type="button" className="faq-secondary-button" onClick={onCancel}>Cancel</button>
//         <button type="button" className="faq-danger-button" onClick={onConfirm}>Delete FAQ</button>
//       </div>
//     </Dialog>
//   );
// }

// export function FaqAskDialog({ onClose, onSubmit }) {
//   return (
//     <Dialog labelledBy="faq-ask-heading" onClose={onClose}>
//       <h2 id="faq-ask-heading">Ask a question</h2>
//       <p className="faq-ask-description">Send a question to the Cityspace help team.</p>
//       <form onSubmit={onSubmit}>
//         <label>Your name<input name="name" required maxLength={100} autoComplete="name" /></label>
//         <label>Email address<input name="email" type="email" required maxLength={254} autoComplete="email" /></label>
//         <label>Your question<textarea name="question" required rows={5} maxLength={2000} placeholder="Tell us how we can help" /></label>
//         <div className="faq-modal-actions">
//           <button type="button" className="faq-secondary-button" onClick={onClose}>Cancel</button>
//           <button type="submit" className="faq-primary-button">Send question</button>
//         </div>
//       </form>
//     </Dialog>
//   );
// }



function Dialog({
  labelledBy,
  onClose,
  children,
  className = "",
}) {
  return (
    <div
      className="faq-modal-backdrop"
      role="presentation"
      onMouseDown={(event) => {
        if (event.target === event.currentTarget) {
          onClose();
        }
      }}
    >
      <section
        className={`faq-modal ${className}`.trim()}
        role="dialog"
        aria-modal="true"
        aria-labelledby={labelledBy}
      >
        {children}
      </section>
    </div>
  );
}

// ADD / EDIT FAQ
export function FaqEditorDialog({
  faq,
  categories,
  isEditing,
  onClose,
  onSubmit,
  loading = false,
}) {
  return (
    <Dialog
      labelledBy="faq-edit-heading"
      onClose={onClose}
    >
      <h2 id="faq-edit-heading">
        {isEditing ? "Edit FAQ" : "Add FAQ"}
      </h2>

      <form onSubmit={onSubmit}>
        <label>
          Question
          <input
            name="question"
            defaultValue={faq.question || ""}
            required
            maxLength={180}
          />
        </label>

        <label>
          Answer
          <textarea
            name="answer"
            defaultValue={faq.answer || ""}
            required
            rows={5}
            maxLength={2000}
          />
        </label>

        <div className="faq-form-grid">
          <label>
            Category
            <select
              name="categoryId"
              defaultValue={
                faq.categoryId || categories[0]?.id || ""
              }
              required
            >
              {categories.map((category) => (
                <option
                  key={category.id}
                  value={category.id}
                >
                  {category.name}
                </option>
              ))}
            </select>
          </label>

          <label>
            Audience
            <select
              name="audience"
              defaultValue={faq.audience || "Customers"}
            >
              <option>Customers</option>
              <option>Vendors</option>
            </select>
          </label>

          <label>
            Status
            <select
              name="status"
              defaultValue={faq.status || "Draft"}
            >
              <option>Draft</option>
              <option>Published</option>
            </select>
          </label>
        </div>

        <div className="faq-modal-actions">
          <button
            type="button"
            className="faq-secondary-button"
            onClick={onClose}
            disabled={loading}
          >
            Cancel
          </button>

          <button
            type="submit"
            className="faq-primary-button"
            disabled={loading}
          >
            {loading
              ? "Saving..."
              : isEditing
              ? "Update FAQ"
              : "Save FAQ"}
          </button>
        </div>
      </form>
    </Dialog>
  );
}

// DELETE FAQ
export function FaqDeleteDialog({
  faq,
  onCancel,
  onConfirm,
  loading = false,
}) {
  return (
    <Dialog
      labelledBy="faq-delete-heading"
      onClose={onCancel}
      className="faq-confirm-modal"
    >
      <h2 id="faq-delete-heading">
        Delete this FAQ?
      </h2>

      <p>
        Remove "{faq.question}"?
        You can undo this from the confirmation message.
      </p>

      <div className="faq-modal-actions">
        <button
          type="button"
          className="faq-secondary-button"
          onClick={onCancel}
          disabled={loading}
        >
          Cancel
        </button>

        <button
          type="button"
          className="faq-danger-button"
          onClick={onConfirm}
          disabled={loading}
        >
          {loading ? "Deleting..." : "Delete FAQ"}
        </button>
      </div>
    </Dialog>
  );
}

// ASK CUSTOMER QUESTION
export function FaqAskDialog({
  onClose,
  onSubmit,
  loading = false,
}) {
  return (
    <Dialog
      labelledBy="faq-ask-heading"
      onClose={onClose}
    >
      <h2 id="faq-ask-heading">
        Ask a question
      </h2>

      <p className="faq-ask-description">
        Send a question to the Cityspace help team.
      </p>

      <form onSubmit={onSubmit}>
        <label>
          Your name
          <input
            name="name"
            required
            maxLength={100}
            autoComplete="name"
          />
        </label>

        <label>
          Email address
          <input
            name="email"
            type="email"
            required
            maxLength={254}
            autoComplete="email"
          />
        </label>

        <label>
          Your question
          <textarea
            name="question"
            required
            rows={5}
            maxLength={2000}
            placeholder="Tell us how we can help"
          />
        </label>

        <div className="faq-modal-actions">
          <button
            type="button"
            className="faq-secondary-button"
            onClick={onClose}
            disabled={loading}
          >
            Cancel
          </button>

          <button
            type="submit"
            className="faq-primary-button"
            disabled={loading}
          >
            {loading ? "Sending..." : "Send question"}
          </button>
        </div>
      </form>
    </Dialog>
  );
}
