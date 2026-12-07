// Shapes of the data exchanged with the backend REST API.

export type ActionName =
  | 'ON' | 'OFF' | 'INCREASE' | 'DECREASE' | 'SET' | 'DIM' | 'BRIGHTEN' | 'LOCK' | 'UNLOCK';

export type DeviceType = 'LIGHT' | 'THERMOSTAT' | 'FAN' | 'DOOR_LOCK';

export interface DeviceState {
  isOn: boolean;
  status: string;
  brightness?: number;
  temperature?: number;
  speed?: number;
  locked?: boolean;
}

export interface Device {
  name: string;
  type: DeviceType;
  room?: string;
  state: DeviceState;
}

export interface DeviceCommand {
  device: string;
  action: ActionName;
  parameter?: number;
}

export interface Interpretation {
  rawCommand: string;
  commands: DeviceCommand[];
  confidence: number;
  alternatives: string[];
  parseTree: string;
  scene?: string;
}

export interface CommandResult {
  device: string;
  action: ActionName;
  parameter?: number;
  success: boolean;
  message: string;
  state: Partial<DeviceState>;
}

export interface ExecutionReport {
  success: boolean;
  summary: string;
  results: CommandResult[];
}

export interface CommandResponse {
  success: boolean;
  interpretation?: Interpretation;
  execution?: ExecutionReport;
}

export interface HistoryEntry {
  id: number;
  timestamp: string;
  rawCommand: string;
  confidence: number;
  success: boolean;
  results: CommandResult[];
}

export interface Scene {
  name: string;
  description: string;
  triggers: string[];
  steps: DeviceCommand[];
}

export type BackendStatus = 'checking' | 'online' | 'offline';

export type Tab = 'voice' | 'text' | 'devices' | 'history';
