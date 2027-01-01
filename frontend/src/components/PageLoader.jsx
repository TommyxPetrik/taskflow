export default function PageLoader() {
  return (
    <div
      className="d-flex justify-content-center align-items-center"
      style={{ minHeight: "60vh" }}
      role="status"
    >
      <div className="text-center">
        <div className="spinner-border text-primary mb-3">
          <span className="visually-hidden">Loading...</span>
        </div>

        <p className="text-secondary">Loading page...</p>
      </div>
    </div>
  );
}
