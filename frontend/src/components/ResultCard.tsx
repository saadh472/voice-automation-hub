import type { CommandResponse } from '../types';

interface Props {
  result: CommandResponse | null;
  /** Called when the user clicks one of the "did you mean" suggestions. */
  onAlternative?: (command: string) => void;
  disabled?: boolean;
}

/** What was heard, how it was understood (parse tree, confidence) and what each device did. */
export function ResultCard({ result, onAlternative, disabled }: Props) {
  if (!result) return null;
  const { interpretation, execution } = result;
  const allOk = execution?.success ?? result.success;
  const title = interpretation?.scene
    ? `Scene: ${interpretation.scene}`
    : allOk
      ? 'Command executed'
      : 'Some commands failed';

  return (
    <div className="result-box">
      <div className="result-header">
        <span className="result-icon">{allOk ? '✅' : '⚠️'}</span>
        <span>{title}</span>
      </div>

      {interpretation && (
        <div className="result-item">
          <span className="result-label">Heard:</span>
          <span className="result-value">“{interpretation.rawCommand}”</span>
        </div>
      )}

      {execution && (
        <ul className="result-list">
          {execution.results.map((r, i) => (
            <li key={`${r.device}-${i}`} className={`result-line ${r.success ? 'ok' : 'failed'}`}>
              <span className="result-value device">{r.device}</span>
              <span className="result-value action">
                {r.action}
                {r.parameter !== undefined && r.parameter !== null ? ` ${r.parameter}` : ''}
              </span>
              <span className="result-message">{r.message}</span>
            </li>
          ))}
        </ul>
      )}

      {interpretation && (
        <div className="confidence-indicator">
          <span className="confidence-label">Confidence:</span>
          <div className="confidence-bar">
            <div className="confidence-fill" style={{ width: `${interpretation.confidence * 100}%` }}>
              {Math.round(interpretation.confidence * 100)}%
            </div>
          </div>
        </div>
      )}

      {interpretation?.parseTree && (
        <div className="parse-tree">
          <span className="result-label">Parse tree (Interpreter + Composite):</span>
          <code>{interpretation.parseTree}</code>
        </div>
      )}

      {interpretation && interpretation.alternatives.length > 0 && (
        <div className="alternatives">
          <span className="result-label">Did you mean:</span>
          <div className="example-chips">
            {interpretation.alternatives.map((alt) => (
              <button
                key={alt}
                type="button"
                className="example-chip"
                onClick={() => onAlternative?.(alt)}
                disabled={disabled || !onAlternative}
              >
                {alt}
              </button>
            ))}
          </div>
        </div>
      )}
    </div>
  );
}
