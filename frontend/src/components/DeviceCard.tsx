import { memo } from 'react';
import type { Device, DeviceType } from '../types';

const ICONS: Record<DeviceType, string> = {
  LIGHT: '💡',
  THERMOSTAT: '🌡️',
  FAN: '🌀',
  DOOR_LOCK: '🔒',
};

interface Props {
  device: Device;
  onToggle: (device: Device) => void;
  disabled?: boolean;
}

export const DeviceCard = memo(function DeviceCard({ device, onToggle, disabled }: Props) {
  const { type, state } = device;
  const active = state.isOn;
  const toggleLabel =
    type === 'DOOR_LOCK' ? (active ? 'Unlock' : 'Lock') : active ? 'Turn off' : 'Turn on';
  const icon = type === 'DOOR_LOCK' && !active ? '🔓' : ICONS[type];

  return (
    <div className={`device-card ${active ? 'active' : ''}`}>
      <div className="device-header">
        <div className="device-icon">{icon}</div>
        <button
          type="button"
          className={`device-toggle ${active ? 'on' : 'off'}`}
          onClick={() => onToggle(device)}
          disabled={disabled}
          title={`${toggleLabel} the ${device.name}`}
          aria-label={`${toggleLabel} the ${device.name}`}
        >
          <span className={`device-status ${active ? 'on' : 'off'}`}>{state.status}</span>
        </button>
      </div>
      <div className="device-name">{device.name}</div>

      {type === 'LIGHT' && state.brightness !== undefined && (
        <div className="device-metric">
          <span className="metric-label">Brightness</span>
          <div className="metric-bar">
            <div className="metric-fill" style={{ width: `${state.brightness}%` }}>
              {state.brightness}%
            </div>
          </div>
        </div>
      )}

      {type === 'THERMOSTAT' && state.temperature !== undefined && (
        <div className="device-metric">
          <span className="metric-value">{state.temperature}°F</span>
        </div>
      )}

      {type === 'FAN' && state.speed !== undefined && (
        <div className="device-metric">
          <span className="metric-label">Speed</span>
          <span className="metric-value">{state.speed} / 3</span>
        </div>
      )}
    </div>
  );
});
