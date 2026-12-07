import axios from 'axios';
import type {
  CommandResponse,
  Device,
  DeviceCommand,
  ExecutionReport,
  HistoryEntry,
  Scene,
} from './types';

// All requests go to /api, which the Vite dev server proxies to the Spring Boot backend.
const http = axios.create({ baseURL: '/api', timeout: 10000 });

export const api = {
  /** Interpret and execute a sentence in one round trip. */
  runCommand: (command: string) =>
    http.post<CommandResponse>('/commands', { command }).then((r) => r.data),

  /** Execute structured commands directly (used by the device toggles). */
  execute: (commands: DeviceCommand[], rawCommand?: string) =>
    http.post<CommandResponse>('/execute', { commands, rawCommand }).then((r) => r.data),

  devices: () => http.get<{ devices: Device[] }>('/devices').then((r) => r.data.devices),

  history: () => http.get<HistoryEntry[]>('/history').then((r) => r.data),

  scenes: () => http.get<Scene[]>('/scenes').then((r) => r.data),
};

/** Best user-facing message for a failed request. */
export function errorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as { error?: string; execution?: ExecutionReport } | undefined;
    if (data?.error) return data.error;
    if (data?.execution?.summary) return data.execution.summary;
    if (!error.response) return 'Cannot reach the server. Is the backend running?';
  }
  return error instanceof Error ? error.message : 'Something went wrong.';
}

/** The command a device card's toggle button sends: lock/unlock for the door, on/off otherwise. */
export function toggleCommand(device: Device): DeviceCommand {
  if (device.type === 'DOOR_LOCK') {
    return { device: device.name, action: device.state.isOn ? 'UNLOCK' : 'LOCK' };
  }
  return { device: device.name, action: device.state.isOn ? 'OFF' : 'ON' };
}
