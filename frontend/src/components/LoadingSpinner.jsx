export function LoadingSpinner() {
  return <div className="spinner" />;
}

export function ErrorMessage({ message, onRetry }) {
  return (
    <div className="error-box">
      <p>{message}</p>
      {onRetry && <button onClick={onRetry} className="btn btn-sm">Retry</button>}
    </div>
  );
}
