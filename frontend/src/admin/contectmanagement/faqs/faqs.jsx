// import { useEffect, useMemo, useState } from 'react';
// import './faqs.css';
// import sampleData from './faqs.json';
// import faqApi from './faqsApi';
// import { FaqAskDialog, FaqDeleteDialog, FaqEditorDialog } from './FaqDialogs';
// import FaqPageView from './FaqPageView';
// import { createCategoryId, normalizeFaqPayload } from './faqUtils';

// if (import.meta.hot) import.meta.hot.accept('./faqs.json', () => window.location.reload());

// export default function FAQs() {
//   const [categories, setCategories] = useState(sampleData.categories);
//   const [faqs, setFaqs] = useState(sampleData.faqs);
//   const [selectedCategory, setSelectedCategory] = useState('all');
//   const [activeTab, setActiveTab] = useState('manage');
//   const [search, setSearch] = useState('');
//   const [audience, setAudience] = useState('All audiences');
//   const [status, setStatus] = useState('All statuses');
//   const [categoryName, setCategoryName] = useState('');
//   const [editingFaq, setEditingFaq] = useState(null);
//   const [deletingFaq, setDeletingFaq] = useState(null);
//   const [askingQuestion, setAskingQuestion] = useState(false);
//   const [previewAudience, setPreviewAudience] = useState('Customers');
//   const [expandedPreview, setExpandedPreview] = useState(null);
//   const [apiState, setApiState] = useState('loading');
//   const [notice, setNotice] = useState('');
//   const [undoRemoval, setUndoRemoval] = useState(null);

//   useEffect(() => {
//     let active = true;
//     faqApi.list()
//       .then((response) => {
//         const data = normalizeFaqPayload(response);
//         if (active) {
//           setCategories(data.categories);
//           setFaqs(data.faqs);
//           setApiState('connected');
//         }
//       })
//       .catch((error) => {
//         console.warn('FAQ API unavailable; using included sample data.', error);
//         if (active) setApiState('demo');
//       });
//     return () => { active = false; };
//   }, []);

//   const filteredFaqs = useMemo(() => {
//     const query = search.trim().toLowerCase();
//     return faqs.filter((faq) => (
//       (selectedCategory === 'all' || faq.categoryId === selectedCategory) &&
//       (audience === 'All audiences' || faq.audience === audience) &&
//       (status === 'All statuses' || faq.status === status) &&
//       (!query || `${faq.question} ${faq.answer}`.toLowerCase().includes(query))
//     ));
//   }, [faqs, selectedCategory, audience, status, search]);

//   const previewFaqs = useMemo(() => faqs.filter((faq) => (
//     faq.status === 'Published' &&
//     faq.audience === previewAudience &&
//     (selectedCategory === 'all' || faq.categoryId === selectedCategory) &&
//     (!search.trim() || `${faq.question} ${faq.answer}`.toLowerCase().includes(search.trim().toLowerCase()))
//   )), [faqs, previewAudience, selectedCategory, search]);

//   const showError = (action, error) => {
//     const message = error.response?.data?.message || error.message || 'Unknown error';
//     setNotice(`${action} failed: ${message}`);
//   };

//   const saveFaq = async (event) => {
//     event.preventDefault();
//     const formData = new FormData(event.currentTarget);
//     const isExistingFaq = Boolean(editingFaq?.id);
//     const draft = {
//       question: String(formData.get('question') || '').trim(),
//       answer: String(formData.get('answer') || '').trim(),
//       categoryId: String(formData.get('categoryId') || ''),
//       audience: String(formData.get('audience') || 'Customers'),
//       status: String(formData.get('status') || 'Draft')
//     };
//     if (!draft.question || !draft.answer || !draft.categoryId) {
//       setNotice('Question, answer, and category are required.');
//       return;
//     }

//     try {
//       let savedFaq = {
//         ...draft,
//         id: isExistingFaq ? editingFaq.id : `faq-${Date.now()}`,
//         views: isExistingFaq ? Number(editingFaq.views || 0) : 0,
//         helpfulPercent: isExistingFaq ? Number(editingFaq.helpfulPercent || 0) : 0
//       };
//       if (apiState === 'connected') {
//         const response = isExistingFaq
//           ? await faqApi.update(editingFaq.id, draft)
//           : await faqApi.create(draft);
//         const result = response?.faq || response;
//         savedFaq = {
//           ...savedFaq,
//           ...(result && typeof result === 'object' ? result : {}),
//           id: String(result?.id ?? savedFaq.id),
//           categoryId: String(result?.categoryId ?? draft.categoryId)
//         };
//       }
//       setFaqs((current) => isExistingFaq
//         ? current.map((faq) => faq.id === editingFaq.id ? { ...faq, ...savedFaq } : faq)
//         : [savedFaq, ...current]);
//       setEditingFaq(null);
//       setUndoRemoval(null);
//       setNotice(apiState === 'connected' ? 'FAQ saved.' : 'FAQ saved in this session (demo mode).');
//     } catch (error) {
//       showError('Saving FAQ', error);
//     }
//   };

//   const addCategory = async (event) => {
//     event.preventDefault();
//     const name = categoryName.trim();
//     if (!name) return;
//     if (categories.some((category) => category.name.toLowerCase() === name.toLowerCase())) {
//       setNotice('That category already exists.');
//       return;
//     }
//     const category = { id: createCategoryId(name), name };
//     try {
//       let savedCategory = category;
//       if (apiState === 'connected') {
//         const response = await faqApi.createCategory({ name });
//         const result = response?.category || response;
//         savedCategory = {
//           ...category,
//           ...(result && typeof result === 'object' ? result : {}),
//           id: String(result?.id ?? category.id),
//           name: result?.name || category.name
//         };
//       }
//       setCategories((current) => [...current, savedCategory]);
//       setCategoryName('');
//       setSelectedCategory(savedCategory.id);
//       setUndoRemoval(null);
//       setNotice(apiState === 'connected' ? 'Category created.' : 'Category created in this session (demo mode).');
//     } catch (error) {
//       showError('Creating category', error);
//     }
//   };

//   const confirmDelete = async () => {
//     if (!deletingFaq) return;
//     try {
//       if (apiState === 'connected') await faqApi.remove(deletingFaq.id);
//       const removedIndex = faqs.findIndex((faq) => faq.id === deletingFaq.id);
//       setFaqs((current) => current.filter((faq) => faq.id !== deletingFaq.id));
//       setUndoRemoval({ faq: deletingFaq, index: removedIndex });
//       setNotice(apiState === 'connected' ? 'FAQ deleted.' : 'FAQ deleted in this session (demo mode).');
//       setDeletingFaq(null);
//     } catch (error) {
//       showError('Deleting FAQ', error);
//     }
//   };

//   const submitQuestion = async (event) => {
//     event.preventDefault();
//     const formData = new FormData(event.currentTarget);
//     const request = {
//       name: String(formData.get('name') || '').trim(),
//       email: String(formData.get('email') || '').trim(),
//       question: String(formData.get('question') || '').trim(),
//       audience: previewAudience
//     };
//     if (!request.name || !request.email || !request.question) {
//       setNotice('Please enter your name, email, and question.');
//       return;
//     }

//     try {
//       if (apiState === 'connected') {
//         await faqApi.askQuestion(request);
//         setNotice('Your question was sent to our help team.');
//       } else {
//         setNotice('Question captured in the preview. It has not been sent to a support team.');
//       }
//       setAskingQuestion(false);
//     } catch (error) {
//       showError('Sending your question', error);
//     }
//   };

//   const undoDelete = async () => {
//     if (!undoRemoval) return;
//     const { faq, index } = undoRemoval;
//     try {
//       let restoredFaq = faq;
//       if (apiState === 'connected') {
//         const response = await faqApi.create(faq);
//         const result = response?.faq || response;
//         restoredFaq = {
//           ...faq,
//           ...(result && typeof result === 'object' ? result : {}),
//           id: String(result?.id ?? faq.id),
//           categoryId: String(result?.categoryId ?? faq.categoryId)
//         };
//       }
//       setFaqs((current) => {
//         if (current.some((item) => item.id === restoredFaq.id)) return current;
//         const restored = [...current];
//         restored.splice(Math.max(0, Math.min(index, restored.length)), 0, restoredFaq);
//         return restored;
//       });
//       setUndoRemoval(null);
//       setNotice(apiState === 'connected' ? 'FAQ restored.' : 'FAQ restored in this session (demo mode).');
//     } catch (error) {
//       showError('Restoring FAQ', error);
//     }
//   };

//   const categoryCount = (id) => faqs.filter((faq) => id === 'all' || faq.categoryId === id).length;
//   const categoryLabel = (id) => categories.find((category) => category.id === id)?.name || 'Uncategorized';

//   return (
//     <>
//       <FaqPageView
//         activeTab={activeTab}
//         apiState={apiState}
//         categories={categories}
//         categoryCount={categoryCount}
//         categoryLabel={categoryLabel}
//         categoryName={categoryName}
//         expandedPreview={expandedPreview}
//         filteredFaqs={filteredFaqs}
//         notice={notice}
//         previewAudience={previewAudience}
//         previewFaqs={previewFaqs}
//         search={search}
//         selectedCategory={selectedCategory}
//         setActiveTab={setActiveTab}
//         setAskingQuestion={setAskingQuestion}
//         setAudience={setAudience}
//         setCategoryName={setCategoryName}
//         setExpandedPreview={setExpandedPreview}
//         setPreviewAudience={setPreviewAudience}
//         setSearch={setSearch}
//         setSelectedCategory={setSelectedCategory}
//         setStatus={setStatus}
//         status={status}
//         audience={audience}
//         onAddCategory={addCategory}
//         onAddFaq={() => setEditingFaq({ categoryId: selectedCategory === 'all' ? categories[0]?.id : selectedCategory, audience: 'Customers', status: 'Draft' })}
//         onDeleteFaq={setDeletingFaq}
//         onDismissNotice={() => { setNotice(''); setUndoRemoval(null); }}
//         onEditFaq={setEditingFaq}
//         onUndoDelete={undoDelete}
//         undoRemoval={undoRemoval}
//       />
//       {editingFaq && <FaqEditorDialog faq={editingFaq} categories={categories} isEditing={Boolean(editingFaq.id)} onClose={() => setEditingFaq(null)} onSubmit={saveFaq} />}
//       {deletingFaq && <FaqDeleteDialog faq={deletingFaq} onCancel={() => setDeletingFaq(null)} onConfirm={confirmDelete} />}
//       {askingQuestion && <FaqAskDialog onClose={() => setAskingQuestion(false)} onSubmit={submitQuestion} />}
//     </>
//   );
// }


// import { useEffect, useMemo, useState } from "react";

// import "./faqs.css";
// import faqApi from "./faqsApi";

// import {
//   FaqAskDialog,
//   FaqDeleteDialog,
//   FaqEditorDialog,
// } from "./FaqDialogs";

// import FaqPageView from "./FaqPageView";

// import {
//   createCategoryId,
//   normalizeFaqPayload,
// } from "./faqUtils";

// export default function FAQs() {
//   const [categories, setCategories] = useState([]);
//   const [faqs, setFaqs] = useState([]);

//   const [selectedCategory, setSelectedCategory] = useState("all");
//   const [activeTab, setActiveTab] = useState("manage");

//   const [search, setSearch] = useState("");
//   const [audience, setAudience] = useState("All audiences");
//   const [status, setStatus] = useState("All statuses");

//   const [categoryName, setCategoryName] = useState("");

//   const [editingFaq, setEditingFaq] = useState(null);
//   const [deletingFaq, setDeletingFaq] = useState(null);
//   const [askingQuestion, setAskingQuestion] = useState(false);

//   const [previewAudience, setPreviewAudience] = useState("Customers");
//   const [expandedPreview, setExpandedPreview] = useState(null);

//   const [apiState, setApiState] = useState("loading");
//   const [notice, setNotice] = useState("");
//   const [undoRemoval, setUndoRemoval] = useState(null);

//   // GET FAQ LIST AND CATEGORIES
//  const fetchFaqs = async () => {
//   try {
//     setApiState("loading");

//     const response = await faqApi.list();

//     console.log("Full FAQ API response:", response);
//     console.log("Response type:", typeof response);
//     console.log("Is array:", Array.isArray(response));

//     const data = normalizeFaqPayload(response);

//     setCategories(data.categories || []);
//     setFaqs(data.faqs || []);

//     setApiState("connected");
//     setNotice("");

//   } catch (error) {
//     console.error("Failed to fetch FAQs:", error);

//     setApiState("error");

//     setNotice(
//       error.response?.data?.message ||
//       error.message ||
//       "Failed to load FAQs."
//     );
//   }
// };

//   useEffect(() => {
//     fetchFaqs();
//   }, []);

//   // SEARCH AND FILTER FAQS
//   const filteredFaqs = useMemo(() => {
//     const query = search.trim().toLowerCase();

//     return faqs.filter((faq) => {
//       return (
//         (selectedCategory === "all" ||
//           String(faq.categoryId) === String(selectedCategory)) &&

//         (audience === "All audiences" ||
//           faq.audience === audience) &&

//         (status === "All statuses" ||
//           faq.status === status) &&

//         (!query ||
//           `${faq.question} ${faq.answer}`
//             .toLowerCase()
//             .includes(query))
//       );
//     });
//   }, [faqs, selectedCategory, audience, status, search]);

//   // PREVIEW PUBLISHED FAQS
//   const previewFaqs = useMemo(() => {
//     const query = search.trim().toLowerCase();

//     return faqs.filter((faq) => {
//       return (
//         faq.status === "Published" &&
//         faq.audience === previewAudience &&

//         (selectedCategory === "all" ||
//           String(faq.categoryId) === String(selectedCategory)) &&

//         (!query ||
//           `${faq.question} ${faq.answer}`
//             .toLowerCase()
//             .includes(query))
//       );
//     });
//   }, [faqs, previewAudience, selectedCategory, search]);

//   // ERROR HANDLER
//   const showError = (action, error) => {
//     console.error(`${action} failed:`, error);

//     const message =
//       error.response?.data?.message ||
//       error.message ||
//       "Unknown error";

//     setNotice(`${action} failed: ${message}`);
//   };

//   // CREATE / UPDATE FAQ
//   const saveFaq = async (event) => {
//     event.preventDefault();

//     const formData = new FormData(event.currentTarget);

//     const isExistingFaq = Boolean(editingFaq?.id);

//     const draft = {
//       question: String(formData.get("question") || "").trim(),
//       answer: String(formData.get("answer") || "").trim(),
//       categoryId: String(formData.get("categoryId") || ""),
//       audience: String(formData.get("audience") || "Customers"),
//       status: String(formData.get("status") || "Draft"),
//     };

//     if (!draft.question || !draft.answer || !draft.categoryId) {
//       setNotice("Question, answer, and category are required.");
//       return;
//     }

//     try {
//       const response = isExistingFaq
//         ? await faqApi.update(editingFaq.id, draft)
//         : await faqApi.create(draft);

//       const result = response?.data?.faq ||
//         response?.data ||
//         response?.faq ||
//         response;

//       if (!result || typeof result !== "object") {
//         throw new Error("Invalid FAQ response from backend.");
//       }

//       const savedFaq = {
//         ...draft,
//         ...result,
//         id: String(result.id ?? result.faqId ?? editingFaq?.id ?? ""),
//         categoryId: String(
//           result.categoryId ??
//           result.category_id ??
//           draft.categoryId
//         ),
//       };

//       if (!savedFaq.id) {
//         throw new Error("Backend did not return the FAQ ID.");
//       }

//       setFaqs((current) =>
//         isExistingFaq
//           ? current.map((faq) =>
//               String(faq.id) === String(editingFaq.id)
//                 ? { ...faq, ...savedFaq }
//                 : faq
//             )
//           : [savedFaq, ...current]
//       );

//       setEditingFaq(null);
//       setUndoRemoval(null);

//       setNotice(
//         isExistingFaq
//           ? "FAQ updated successfully."
//           : "FAQ created successfully."
//       );

//     } catch (error) {
//       showError("Saving FAQ", error);
//     }
//   };

//   // CREATE CATEGORY
//   const addCategory = async (event) => {
//     event.preventDefault();

//     const name = categoryName.trim();

//     if (!name) return;

//     const exists = categories.some(
//       (category) =>
//         category.name.toLowerCase() === name.toLowerCase()
//     );

//     if (exists) {
//       setNotice("That category already exists.");
//       return;
//     }

//     try {
//       const response = await faqApi.createCategory({ name });

//       const result =
//         response?.data?.category ||
//         response?.data ||
//         response?.category ||
//         response;

//       const savedCategory = {
//         ...result,
//         id: String(
//           result.id ??
//           result.categoryId ??
//           createCategoryId(name)
//         ),
//         name: result.name || result.categoryName || name,
//       };

//       setCategories((current) => [
//         ...current,
//         savedCategory,
//       ]);

//       setCategoryName("");
//       setSelectedCategory(savedCategory.id);
//       setUndoRemoval(null);

//       setNotice("Category created successfully.");

//     } catch (error) {
//       showError("Creating category", error);
//     }
//   };

//   // DELETE FAQ
//   const confirmDelete = async () => {
//     if (!deletingFaq) return;

//     try {
//       await faqApi.remove(deletingFaq.id);

//       const removedIndex = faqs.findIndex(
//         (faq) => String(faq.id) === String(deletingFaq.id)
//       );

//       setFaqs((current) =>
//         current.filter(
//           (faq) => String(faq.id) !== String(deletingFaq.id)
//         )
//       );

//       setUndoRemoval({
//         faq: deletingFaq,
//         index: removedIndex,
//       });

//       setNotice("FAQ deleted successfully.");

//       setDeletingFaq(null);

//     } catch (error) {
//       showError("Deleting FAQ", error);
//     }
//   };

//   // ASK CUSTOMER QUESTION
//   const submitQuestion = async (event) => {
//     event.preventDefault();

//     const formData = new FormData(event.currentTarget);

//     const request = {
//       name: String(formData.get("name") || "").trim(),
//       email: String(formData.get("email") || "").trim(),
//       question: String(formData.get("question") || "").trim(),
//       audience: previewAudience,
//     };

//     if (!request.name || !request.email || !request.question) {
//       setNotice("Please enter your name, email, and question.");
//       return;
//     }

//     try {
//       await faqApi.askQuestion(request);

//       setNotice("Your question was sent successfully.");

//       setAskingQuestion(false);

//     } catch (error) {
//       showError("Sending your question", error);
//     }
//   };

//   // RESTORE DELETED FAQ
//   const undoDelete = async () => {
//     if (!undoRemoval) return;

//     const { faq, index } = undoRemoval;

//     try {
//       const response = await faqApi.create(faq);

//       const result =
//         response?.data?.faq ||
//         response?.data ||
//         response?.faq ||
//         response;

//       const restoredFaq = {
//         ...faq,
//         ...result,
//         id: String(result.id ?? result.faqId ?? faq.id),
//         categoryId: String(
//           result.categoryId ??
//           result.category_id ??
//           faq.categoryId
//         ),
//       };

//       setFaqs((current) => {
//         if (
//           current.some(
//             (item) => String(item.id) === String(restoredFaq.id)
//           )
//         ) {
//           return current;
//         }

//         const restored = [...current];

//         restored.splice(
//           Math.max(0, Math.min(index, restored.length)),
//           0,
//           restoredFaq
//         );

//         return restored;
//       });

//       setUndoRemoval(null);

//       setNotice("FAQ restored successfully.");

//     } catch (error) {
//       showError("Restoring FAQ", error);
//     }
//   };

//   // CATEGORY COUNT
//   const categoryCount = (id) =>
//     faqs.filter(
//       (faq) =>
//         id === "all" ||
//         String(faq.categoryId) === String(id)
//     ).length;

//   // CATEGORY LABEL
//   const categoryLabel = (id) =>
//     categories.find(
//       (category) => String(category.id) === String(id)
//     )?.name || "Uncategorized";

//   return (
//     <>
//       <FaqPageView
//         activeTab={activeTab}
//         apiState={apiState}
//         categories={categories}
//         categoryCount={categoryCount}
//         categoryLabel={categoryLabel}
//         categoryName={categoryName}
//         expandedPreview={expandedPreview}
//         filteredFaqs={filteredFaqs}
//         notice={notice}
//         previewAudience={previewAudience}
//         previewFaqs={previewFaqs}
//         search={search}
//         selectedCategory={selectedCategory}
//         setActiveTab={setActiveTab}
//         setAskingQuestion={setAskingQuestion}
//         setAudience={setAudience}
//         setCategoryName={setCategoryName}
//         setExpandedPreview={setExpandedPreview}
//         setPreviewAudience={setPreviewAudience}
//         setSearch={setSearch}
//         setSelectedCategory={setSelectedCategory}
//         setStatus={setStatus}
//         status={status}
//         audience={audience}
//         onAddCategory={addCategory}
//         onAddFaq={() =>
//           setEditingFaq({
//             categoryId:
//               selectedCategory === "all"
//                 ? categories[0]?.id
//                 : selectedCategory,
//             audience: "Customers",
//             status: "Draft",
//           })
//         }
//         onDeleteFaq={setDeletingFaq}
//         onDismissNotice={() => {
//           setNotice("");
//           setUndoRemoval(null);
//         }}
//         onEditFaq={setEditingFaq}
//         onUndoDelete={undoDelete}
//         undoRemoval={undoRemoval}
//       />

//       {editingFaq && (
//         <FaqEditorDialog
//           faq={editingFaq}
//           categories={categories}
//           isEditing={Boolean(editingFaq.id)}
//           onClose={() => setEditingFaq(null)}
//           onSubmit={saveFaq}
//         />
//       )}

//       {deletingFaq && (
//         <FaqDeleteDialog
//           faq={deletingFaq}
//           onCancel={() => setDeletingFaq(null)}
//           onConfirm={confirmDelete}
//         />
//       )}

//       {askingQuestion && (
//         <FaqAskDialog
//           onClose={() => setAskingQuestion(false)}
//           onSubmit={submitQuestion}
//         />
//       )}
//     </>
//   );
// }


import { useEffect, useMemo, useState } from "react";

import "./faqs.css";
import faqApi from "./faqsApi";

import {
  FaqAskDialog,
  FaqDeleteDialog,
  FaqEditorDialog,
} from "./FaqDialogs";

import FaqPageView from "./FaqPageView";

import {
  createCategoryId,
  normalizeFaqPayload,
} from "./faqUtils";

export default function FAQs() {
  const [categories, setCategories] = useState([]);
  const [faqs, setFaqs] = useState([]);

  const [selectedCategory, setSelectedCategory] = useState("all");
  const [activeTab, setActiveTab] = useState("manage");

  const [search, setSearch] = useState("");
  const [audience, setAudience] = useState("All audiences");
  const [status, setStatus] = useState("All statuses");

  const [categoryName, setCategoryName] = useState("");

  const [editingFaq, setEditingFaq] = useState(null);
  const [deletingFaq, setDeletingFaq] = useState(null);
  const [askingQuestion, setAskingQuestion] = useState(false);

  const [previewAudience, setPreviewAudience] = useState("Customers");
  const [expandedPreview, setExpandedPreview] = useState(null);

  const [apiState, setApiState] = useState("loading");
  const [notice, setNotice] = useState("");
  const [undoRemoval, setUndoRemoval] = useState(null);

  // FETCH FAQ LIST AND CATEGORIES
  const fetchFaqs = async () => {
    try {
      setApiState("loading");
      setNotice("");

      // faqsApi.list() already returns the unwrapped API payload
      const response = await faqApi.list();

      console.log("FAQ API response:", response);
      console.log(
        "FAQ API response JSON:",
        JSON.stringify(response, null, 2)
      );

      const data = normalizeFaqPayload(response);

      console.log("Normalized FAQ data:", data);

      setFaqs(data.faqs);
      setCategories(data.categories);

      setApiState("connected");
    } catch (error) {
      console.error("Failed to fetch FAQs:", error);

      setApiState("error");

      setNotice(
        error.response?.data?.message ||
          error.message ||
          "Failed to load FAQs."
      );
    }
  };

  useEffect(() => {
    fetchFaqs();
  }, []);

  // SEARCH AND FILTER FAQS
  const filteredFaqs = useMemo(() => {
    const query = search.trim().toLowerCase();

    return faqs.filter((faq) => {
      return (
        (selectedCategory === "all" ||
          String(faq.categoryId) === String(selectedCategory)) &&
        (audience === "All audiences" ||
          faq.audience === audience) &&
        (status === "All statuses" ||
          faq.status === status) &&
        (!query ||
          `${faq.question} ${faq.answer}`
            .toLowerCase()
            .includes(query))
      );
    });
  }, [faqs, selectedCategory, audience, status, search]);

  // PREVIEW PUBLISHED FAQS
  const previewFaqs = useMemo(() => {
    const query = search.trim().toLowerCase();

    return faqs.filter((faq) => {
      return (
        faq.status === "Published" &&
        faq.audience === previewAudience &&
        (selectedCategory === "all" ||
          String(faq.categoryId) === String(selectedCategory)) &&
        (!query ||
          `${faq.question} ${faq.answer}`
            .toLowerCase()
            .includes(query))
      );
    });
  }, [faqs, previewAudience, selectedCategory, search]);

  // COMMON ERROR HANDLER
  const showError = (action, error) => {
    console.error(`${action} failed:`, error);

    const message =
      error.response?.data?.message ||
      error.message ||
      "Unknown error";

    setNotice(`${action} failed: ${message}`);
  };

  // CREATE OR UPDATE FAQ
  const saveFaq = async (event) => {
    event.preventDefault();

    const formData = new FormData(event.currentTarget);

    const isExistingFaq = Boolean(editingFaq?.id);

    const draft = {
      question: String(formData.get("question") || "").trim(),
      answer: String(formData.get("answer") || "").trim(),
      categoryId: String(formData.get("categoryId") || ""),
      audience: String(formData.get("audience") || "Customers"),
      status: String(formData.get("status") || "Draft"),
    };

    if (!draft.question || !draft.answer || !draft.categoryId) {
      setNotice("Question, answer, and category are required.");
      return;
    }

    try {
      const response = isExistingFaq
        ? await faqApi.update(editingFaq.id, draft)
        : await faqApi.create(draft);

      // faqsApi methods return unwrapped response data
      const result =
        response?.faq ??
        response?.data?.faq ??
        response?.data ??
        response;

      const savedFaq = {
        ...draft,
        ...(result && typeof result === "object" ? result : {}),

        id: String(
          result?.id ??
            result?.faqId ??
            result?.faq_id ??
            editingFaq?.id ??
            ""
        ),

        categoryId: String(
          result?.categoryId ??
            result?.category_id ??
            draft.categoryId
        ),

        question:
          result?.question ??
          result?.title ??
          draft.question,

        answer:
          result?.answer ??
          result?.description ??
          draft.answer,

        audience:
          result?.audience ??
          result?.targetAudience ??
          draft.audience,

        status:
          result?.status ??
          draft.status,
      };

      if (!savedFaq.id) {
        throw new Error(
          "FAQ saved but the backend did not return an ID."
        );
      }

      setFaqs((current) =>
        isExistingFaq
          ? current.map((faq) =>
              String(faq.id) === String(editingFaq.id)
                ? { ...faq, ...savedFaq }
                : faq
            )
          : [savedFaq, ...current]
      );

      setEditingFaq(null);
      setUndoRemoval(null);

      setNotice(
        isExistingFaq
          ? "FAQ updated successfully."
          : "FAQ created successfully."
      );
    } catch (error) {
      showError("Saving FAQ", error);
    }
  };

  // CREATE CATEGORY
  const addCategory = async (event) => {
    event.preventDefault();

    const name = categoryName.trim();

    if (!name) {
      setNotice("Please enter a category name.");
      return;
    }

    const exists = categories.some(
      (category) =>
        category.name.toLowerCase() === name.toLowerCase()
    );

    if (exists) {
      setNotice("That category already exists.");
      return;
    }

    try {
      const response = await faqApi.createCategory({ name });

      const result =
        response?.category ??
        response?.data?.category ??
        response?.data ??
        response;

      const savedCategory = {
        ...(result && typeof result === "object" ? result : {}),

        id: String(
          result?.id ??
            result?.categoryId ??
            result?.category_id ??
            createCategoryId(name)
        ),

        name:
          result?.name ??
          result?.categoryName ??
          result?.category_name ??
          name,
      };

      setCategories((current) => [
        ...current,
        savedCategory,
      ]);

      setCategoryName("");
      setSelectedCategory(savedCategory.id);
      setUndoRemoval(null);

      setNotice("Category created successfully.");
    } catch (error) {
      showError("Creating category", error);
    }
  };

  // DELETE FAQ
  const confirmDelete = async () => {
    if (!deletingFaq) return;

    try {
      await faqApi.remove(deletingFaq.id);

      const removedIndex = faqs.findIndex(
        (faq) =>
          String(faq.id) === String(deletingFaq.id)
      );

      setFaqs((current) =>
        current.filter(
          (faq) =>
            String(faq.id) !== String(deletingFaq.id)
        )
      );

      setUndoRemoval({
        faq: deletingFaq,
        index: removedIndex,
      });

      setNotice("FAQ deleted successfully.");

      setDeletingFaq(null);
    } catch (error) {
      showError("Deleting FAQ", error);
    }
  };

  // CUSTOMER ASKS A QUESTION
  const submitQuestion = async (event) => {
    event.preventDefault();

    const formData = new FormData(event.currentTarget);

    const request = {
      name: String(formData.get("name") || "").trim(),
      email: String(formData.get("email") || "").trim(),
      question: String(formData.get("question") || "").trim(),
      audience: previewAudience,
    };

    if (!request.name || !request.email || !request.question) {
      setNotice("Please enter your name, email, and question.");
      return;
    }

    try {
      await faqApi.askQuestion(request);

      setNotice("Your question was sent successfully.");

      setAskingQuestion(false);
    } catch (error) {
      showError("Sending your question", error);
    }
  };

  // RESTORE DELETED FAQ
  const undoDelete = async () => {
    if (!undoRemoval) return;

    const { faq, index } = undoRemoval;

    try {
      const response = await faqApi.create(faq);

      const result =
        response?.faq ??
        response?.data?.faq ??
        response?.data ??
        response;

      const restoredFaq = {
        ...faq,
        ...(result && typeof result === "object" ? result : {}),

        id: String(
          result?.id ??
            result?.faqId ??
            result?.faq_id ??
            faq.id
        ),

        categoryId: String(
          result?.categoryId ??
            result?.category_id ??
            faq.categoryId
        ),
      };

      setFaqs((current) => {
        if (
          current.some(
            (item) =>
              String(item.id) === String(restoredFaq.id)
          )
        ) {
          return current;
        }

        const restored = [...current];

        restored.splice(
          Math.max(0, Math.min(index, restored.length)),
          0,
          restoredFaq
        );

        return restored;
      });

      setUndoRemoval(null);

      setNotice("FAQ restored successfully.");
    } catch (error) {
      showError("Restoring FAQ", error);
    }
  };

  // CATEGORY COUNT
  const categoryCount = (id) =>
    faqs.filter(
      (faq) =>
        id === "all" ||
        String(faq.categoryId) === String(id)
    ).length;

  // CATEGORY LABEL
  const categoryLabel = (id) =>
    categories.find(
      (category) =>
        String(category.id) === String(id)
    )?.name || "Uncategorized";

  return (
    <>
      <FaqPageView
        activeTab={activeTab}
        apiState={apiState}
        categories={categories}
        categoryCount={categoryCount}
        categoryLabel={categoryLabel}
        categoryName={categoryName}
        expandedPreview={expandedPreview}
        filteredFaqs={filteredFaqs}
        notice={notice}
        previewAudience={previewAudience}
        previewFaqs={previewFaqs}
        search={search}
        selectedCategory={selectedCategory}
        setActiveTab={setActiveTab}
        setAskingQuestion={setAskingQuestion}
        setAudience={setAudience}
        setCategoryName={setCategoryName}
        setExpandedPreview={setExpandedPreview}
        setPreviewAudience={setPreviewAudience}
        setSearch={setSearch}
        setSelectedCategory={setSelectedCategory}
        setStatus={setStatus}
        status={status}
        audience={audience}
        onAddCategory={addCategory}
        onAddFaq={() =>
          setEditingFaq({
            categoryId:
              selectedCategory === "all"
                ? categories[0]?.id
                : selectedCategory,
            audience: "Customers",
            status: "Draft",
          })
        }
        onDeleteFaq={setDeletingFaq}
        onDismissNotice={() => {
          setNotice("");
          setUndoRemoval(null);
        }}
        onEditFaq={setEditingFaq}
        onUndoDelete={undoDelete}
        undoRemoval={undoRemoval}
      />

      {editingFaq && (
        <FaqEditorDialog
          faq={editingFaq}
          categories={categories}
          isEditing={Boolean(editingFaq.id)}
          onClose={() => setEditingFaq(null)}
          onSubmit={saveFaq}
        />
      )}

      {deletingFaq && (
        <FaqDeleteDialog
          faq={deletingFaq}
          onCancel={() => setDeletingFaq(null)}
          onConfirm={confirmDelete}
        />
      )}

      {askingQuestion && (
        <FaqAskDialog
          onClose={() => setAskingQuestion(false)}
          onSubmit={submitQuestion}
        />
      )}
    </>
  );
}