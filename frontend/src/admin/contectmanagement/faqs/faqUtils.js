// import sampleData from './faqs.json';

// export function normalizeFaqPayload(payload) {
//   const records = Array.isArray(payload) ? payload : payload?.faqs || payload?.items;
//   if (!Array.isArray(records)) {
//     throw new Error('FAQ API returned an unsupported data format.');
//   }

//   const categoriesById = new Map(
//     (Array.isArray(payload.categories) ? payload.categories : sampleData.categories)
//       .map((category) => {
//         const normalizedCategory = {
//           ...category,
//           id: String(category.id),
//           name: category.name || category.label
//         };
//         return [normalizedCategory.id, normalizedCategory];
//       })
//   );
//   const faqs = records.map((faq, index) => {
//     const categoryValue = faq.category;
//     const rawCategoryId = faq.categoryId ?? (typeof categoryValue === 'object'
//       ? categoryValue?.id
//       : categoryValue);
//     const categoryId = rawCategoryId == null ? '' : String(rawCategoryId);
//     const categoryName = faq.categoryName || categoryValue?.name ||
//       categoriesById.get(categoryId)?.name;
//     if (categoryId && categoryName && !categoriesById.has(categoryId)) {
//       categoriesById.set(categoryId, { id: categoryId, name: categoryName });
//     }
//     return {
//       ...faq,
//       id: String(faq.id ?? `faq-${index + 1}`),
//       categoryId,
//       question: faq.question || faq.title || '',
//       answer: faq.answer || faq.content || ''
//     };
//   });
//   return { categories: [...categoriesById.values()], faqs };
// }

// export function createCategoryId(name) {
//   const slug = name.trim().toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/^-|-$/g, '');
//   return `${slug || 'category'}-${Date.now()}`;
// }



export const createCategoryId = (name) => {
  return name
    .trim()
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, "-")
    .replace(/^-|-$/g, "");
};

const isObject = (value) =>
  value !== null &&
  typeof value === "object" &&
  !Array.isArray(value);

const getArray = (value) => {
  if (Array.isArray(value)) {
    return value;
  }

  if (!isObject(value)) {
    return null;
  }

  const possibleKeys = [
    "faqs",
    "faqList",
    "faqData",
    "questions",
    "items",
    "content",
    "records",
    "results",
    "categories",
    "categoryList",
  ];

  for (const key of possibleKeys) {
    if (Array.isArray(value[key])) {
      return value[key];
    }
  }

  return null;
};

export const normalizeFaqPayload = (response) => {
  if (!response) {
    throw new Error("FAQ API returned an empty response.");
  }

  // Axios response contains API data inside response.data.
  let payload = response.data ?? response;

  // Handle nested API response wrappers.
  for (let i = 0; i < 5; i++) {
    if (Array.isArray(payload)) {
      break;
    }

    if (!isObject(payload)) {
      break;
    }

    if (
      Array.isArray(payload.faqs) ||
      Array.isArray(payload.faqList) ||
      Array.isArray(payload.faqData) ||
      Array.isArray(payload.questions) ||
      Array.isArray(payload.items) ||
      Array.isArray(payload.content)
    ) {
      break;
    }

    if (payload.data !== undefined) {
      payload = payload.data;
      continue;
    }

    if (payload.result !== undefined) {
      payload = payload.result;
      continue;
    }

    if (payload.response !== undefined) {
      payload = payload.response;
      continue;
    }

    break;
  }

  // Direct FAQ array response.
  if (Array.isArray(payload)) {
    return {
      faqs: payload,
      categories: [],
    };
  }

  if (!isObject(payload)) {
    throw new Error(
      "FAQ API returned an unsupported data format."
    );
  }

  // Find FAQ array.
  let faqs = null;

  const faqKeys = [
    "faqs",
    "faqList",
    "faqData",
    "questions",
    "items",
    "content",
    "records",
    "results",
  ];

  for (const key of faqKeys) {
    if (Array.isArray(payload[key])) {
      faqs = payload[key];
      break;
    }
  }

  // Find category array.
  let categories = [];

  const categoryKeys = [
    "categories",
    "categoryList",
    "faqCategories",
  ];

  for (const key of categoryKeys) {
    if (Array.isArray(payload[key])) {
      categories = payload[key];
      break;
    }
  }

  // If no FAQ list exists, check if this is a single FAQ.
  if (
    faqs === null &&
    (payload.question || payload.answer)
  ) {
    faqs = [payload];
  }

  if (faqs === null) {
    console.error("Unsupported FAQ API payload:", response);

    throw new Error(
      "FAQ API response does not contain a FAQ list. " +
      "Check the backend response structure."
    );
  }

  return {
    faqs: faqs.map((faq) => {
      const categoryId =
        faq.categoryId ??
        faq.category_id ??
        faq.category?.id ??
        "";

      return {
        ...faq,
        id: String(faq.id ?? faq.faqId ?? faq.faq_id ?? ""),
        question: faq.question ?? faq.title ?? "",
        answer: faq.answer ?? faq.description ?? "",
        categoryId: String(categoryId),
        audience: faq.audience ?? faq.targetAudience ?? "Customers",
        status: faq.status ?? "Draft",
      };
    }),

    categories: categories.map((category) => ({
      ...category,
      id: String(category.id ?? category.categoryId ?? ""),
      name: category.name ?? category.categoryName ?? "",
    })),
  };
};
