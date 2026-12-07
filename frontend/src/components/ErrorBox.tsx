export function ErrorBox({ message }: { message: string | null }) {
  if (!message) return null;
  return (
    <div className="error-box" role="alert">
      <span className="error-icon">⚠️</span>
      <span className="error-message">{message}</span>
    </div>
  );
}
