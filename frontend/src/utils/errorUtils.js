export function getErrorMessage(error) {
  const data = error.response?.data;

  if (data?.validationErrors) {
    const messages = Object.values(data.validationErrors);

    if (messages.length > 0) {
      return messages.join(". ");
    }
  }

  return data?.message || "Something went wrong. Please try again.";
}
