import type { HistoryEntry } from '../types';
import { HistoryItem } from './HistoryItem';

export function HistoryPanel({ entries }: { entries: HistoryEntry[] }) {
  return (
    <div className="history-panel">
      <div className="panel-header">
        <h2>Command History</h2>
        <p>Every command, newest first, read from the shared repository</p>
      </div>

      {entries.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon">📭</div>
          <h3>No Commands Yet</h3>
          <p>Start using voice or text commands to see history</p>
        </div>
      ) : (
        <div className="history-list">
          {entries.map((entry) => (
            <HistoryItem key={entry.id} entry={entry} />
          ))}
        </div>
      )}
    </div>
  );
}
