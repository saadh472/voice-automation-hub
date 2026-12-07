import type { CommandResponse, Device, Scene } from '../types';
import { DeviceCard } from './DeviceCard';
import { ErrorBox } from './ErrorBox';
import { ResultCard } from './ResultCard';

interface Props {
  devices: Device[];
  scenes: Scene[];
  online: boolean;
  busy: boolean;
  result: CommandResponse | null;
  error: string | null;
  onToggle: (device: Device) => void;
  onCommand: (text: string) => void;
}

export function DevicesPanel({ devices, scenes, online, busy, result, error, onToggle, onCommand }: Props) {
  return (
    <div className="devices-panel">
      <div className="panel-header">
        <h2>Device Control</h2>
        <p>Monitor and control all your smart devices</p>
      </div>

      {devices.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon">🔌</div>
          <h3>No devices loaded</h3>
          <p>Waiting for the backend to respond...</p>
        </div>
      ) : (
        <div className="devices-grid">
          {devices.map((device) => (
            <DeviceCard key={device.name} device={device} onToggle={onToggle} disabled={busy || !online} />
          ))}
        </div>
      )}

      {scenes.length > 0 && (
        <div className="example-hints scenes-section">
          <p className="hint-label">Scenes (one command, many devices):</p>
          <div className="example-chips">
            {scenes.map((scene) => (
              <button
                key={scene.name}
                type="button"
                className="example-chip scene-chip"
                onClick={() => onCommand(scene.triggers[0] ?? scene.name)}
                disabled={busy || !online}
                title={scene.description}
              >
                {scene.name}
                <span className="scene-chip-description">{scene.description}</span>
              </button>
            ))}
          </div>
        </div>
      )}

      <ErrorBox message={error} />
      <ResultCard result={result} />
    </div>
  );
}
