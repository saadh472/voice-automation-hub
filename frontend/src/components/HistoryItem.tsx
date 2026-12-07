import { memo } from 'react';
import type { HistoryEntry } from '../types';

export const HistoryItem = memo(function HistoryItem({ entry }: { entry: HistoryEntry }) {
  return (
    <div className="history-item">
      <div className="history-icon">{entry.success ? '⚡' : '⚠️'}</div>
      <div className="history-content">
        <div className="history-raw">“{entry.rawCommand}”</div>
        <div className="history-commands">
          {entry.results.map((r, i) => (
            <div className="history-command" key={`${r.device}-${i}`} title={r.message}>
              <span className="history-device">{r.device}</span>
              <span className="history-arrow">→</span>
              <span className="history-action">{r.action}</span>
              {r.parameter !== undefined && r.parameter !== null && (
                <>
                  <span className="history-separator">:</span>
                  <span className="history-parameter">{r.parameter}</span>
                </>
              )}
              {!r.success && <span className="history-failed">failed</span>}
            </div>
          ))}
        </div>
        <div className="history-meta history-time">
          <span>{new Date(entry.timestamp).toLocaleString()}</span>
          <span>Confidence {Math.round(entry.confidence * 100)}%</span>
        </div>
      </div>
    </div>
  );
});
