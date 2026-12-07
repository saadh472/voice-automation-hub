import { useState, type FormEvent } from 'react';
import type { CommandResponse } from '../types';
import { ErrorBox } from './ErrorBox';
import { ResultCard } from './ResultCard';

const EXAMPLES = [
  'Turn on the living room light',
  'Set the thermostat to 72',
  'Dim the bedroom light to 30%',
  'Turn on the kitchen light and the fan',
  'Turn off all the lights',
  'Unlock the door',
  'Movie mode',
];

interface Props {
  online: boolean;
  busy: boolean;
  result: CommandResponse | null;
  error: string | null;
  onCommand: (text: string) => Promise<boolean>;
}

export function TextPanel({ online, busy, result, error, onCommand }: Props) {
  const [command, setCommand] = useState('');
  const canSubmit = online && !busy && command.trim().length > 0;

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    if (!canSubmit) return;
    if (await onCommand(command)) setCommand('');
  };

  return (
    <div className="builder-panel">
      <div className="panel-header">
        <h2>Text Command</h2>
        <p>Type your command in natural language</p>
      </div>

      <form className="input-group" onSubmit={submit}>
        <input
          type="text"
          className="command-input"
          placeholder="e.g., Turn on the living room light"
          value={command}
          onChange={(e) => setCommand(e.target.value)}
          disabled={busy || !online}
          maxLength={500}
          aria-label="Command"
        />
        <button
          type="submit"
          className="execute-button"
          disabled={!canSubmit}
          title={!online ? 'Waiting for server...' : !command.trim() ? 'Enter a command first' : 'Execute command'}
        >
          {busy ? 'Processing...' : 'Execute'}
        </button>
      </form>

      <div className="example-hints">
        <p className="hint-label">Try these examples:</p>
        <div className="example-chips">
          {EXAMPLES.map((example) => (
            <button
              key={example}
              type="button"
              className="example-chip"
              onClick={() => setCommand(example)}
              disabled={busy || !online}
            >
              {example}
            </button>
          ))}
        </div>
      </div>

      <ErrorBox message={error} />
      <ResultCard result={result} onAlternative={onCommand} disabled={busy || !online} />
    </div>
  );
}
