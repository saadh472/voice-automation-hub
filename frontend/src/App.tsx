import { useCallback, useEffect, useState } from 'react';
import { api, errorMessage, toggleCommand } from './api';
import { DevicesPanel } from './components/DevicesPanel';
import { HistoryPanel } from './components/HistoryPanel';
import { TextPanel } from './components/TextPanel';
import { VoicePanel } from './components/VoicePanel';
import { useTheme } from './hooks/useTheme';
import type { BackendStatus, CommandResponse, Device, HistoryEntry, Scene, Tab } from './types';
import './App.css';

const POLL_INTERVAL_MS = 5000;

const TABS: { id: Tab; icon: string; label: string }[] = [
  { id: 'voice', icon: '🎤', label: 'Voice' },
  { id: 'text', icon: '⌨️', label: 'Text' },
  { id: 'devices', icon: '🏠', label: 'Devices' },
  { id: 'history', icon: '📋', label: 'History' },
];

/** Copies the device states returned by a command into the device list. */
function withResults(devices: Device[], response: CommandResponse): Device[] {
  const results = response.execution?.results ?? [];
  return devices.map((device) => {
    const latest = [...results].reverse().find((r) => r.device === device.name && r.state.status);
    return latest ? { ...device, state: { ...device.state, ...latest.state } } : device;
  });
}

function App() {
  const { theme, toggleTheme } = useTheme();
  const [tab, setTab] = useState<Tab>('voice');
  const [backendStatus, setBackendStatus] = useState<BackendStatus>('checking');
  const [devices, setDevices] = useState<Device[]>([]);
  const [scenes, setScenes] = useState<Scene[]>([]);
  const [history, setHistory] = useState<HistoryEntry[]>([]);
  const [busy, setBusy] = useState(false);
  const [result, setResult] = useState<CommandResponse | null>(null);
  const [error, setError] = useState<string | null>(null);

  const online = backendStatus === 'online';

  // The device list doubles as the health check: if it loads, the backend is up.
  const refreshDevices = useCallback(async () => {
    try {
      setDevices(await api.devices());
      setBackendStatus('online');
    } catch {
      setBackendStatus('offline');
    }
  }, []);

  const refreshHistory = useCallback(async () => {
    try {
      setHistory(await api.history());
    } catch {
      // shown as offline by the device poll
    }
  }, []);

  useEffect(() => {
    void refreshDevices();
    void refreshHistory();
    const id = setInterval(refreshDevices, POLL_INTERVAL_MS);
    return () => clearInterval(id);
  }, [refreshDevices, refreshHistory]);

  useEffect(() => {
    if (online && scenes.length === 0) {
      api.scenes().then(setScenes).catch(() => undefined);
    }
  }, [online, scenes.length]);

  /** Sends a sentence to the backend. Resolves to true if every resulting command succeeded. */
  const runCommand = useCallback(
    async (text: string): Promise<boolean> => {
      const command = text.trim();
      if (!command) return false;
      setBusy(true);
      setError(null);
      setResult(null);
      try {
        const response = await api.runCommand(command);
        setResult(response);
        setDevices((current) => withResults(current, response));
        if (!response.success) setError(response.execution?.summary ?? 'Some commands failed.');
        return response.success;
      } catch (e) {
        setError(errorMessage(e));
        return false;
      } finally {
        setBusy(false);
        void refreshHistory();
      }
    },
    [refreshHistory],
  );

  const toggleDevice = useCallback(
    async (device: Device) => {
      const command = toggleCommand(device);
      setBusy(true);
      setError(null);
      setResult(null);
      try {
        const response = await api.execute([command], `Dashboard: ${command.action} ${device.name}`);
        setDevices((current) => withResults(current, response));
      } catch (e) {
        setError(errorMessage(e));
      } finally {
        setBusy(false);
        void refreshHistory();
      }
    },
    [refreshHistory],
  );

  const changeTab = (next: Tab) => {
    setTab(next);
    setResult(null);
    setError(null);
    if (next === 'history') void refreshHistory();
  };

  const statusText = online ? 'Connected' : backendStatus === 'offline' ? 'Disconnected' : 'Connecting...';
  const panelProps = { online, busy, result, error };

  return (
    <div className="app">
      <div className="app-container">
        <header className="app-header">
          <div className="header-content">
            <div className="logo-section">
              <div className="logo-icon">🎙️</div>
              <div className="logo-text">
                <h1>Voice Automation Hub</h1>
                <p className="subtitle">Natural-language smart home control</p>
              </div>
            </div>
            <div className="header-actions">
              <button
                type="button"
                className="theme-toggle"
                onClick={toggleTheme}
                title={`Switch to ${theme === 'dark' ? 'light' : 'dark'} mode`}
                aria-label="Toggle theme"
              >
                {theme === 'dark' ? '☀️' : '🌙'}
              </button>
              <div className={`status-indicator ${backendStatus}`}>
                <span className="status-dot"></span>
                <span className="status-text">{statusText}</span>
              </div>
            </div>
          </div>
        </header>

        <nav className="main-nav">
          {TABS.map(({ id, icon, label }) => (
            <button
              key={id}
              type="button"
              className={`nav-item ${tab === id ? 'active' : ''}`}
              onClick={() => changeTab(id)}
            >
              <span className="nav-icon">{icon}</span>
              <span className="nav-label">{label}</span>
              {id === 'history' && history.length > 0 && <span className="nav-badge">{history.length}</span>}
            </button>
          ))}
        </nav>

        <main className="main-content">
          {tab === 'voice' && <VoicePanel {...panelProps} onCommand={runCommand} />}
          {tab === 'text' && <TextPanel {...panelProps} onCommand={runCommand} />}
          {tab === 'devices' && (
            <DevicesPanel
              {...panelProps}
              devices={devices}
              scenes={scenes}
              onToggle={toggleDevice}
              onCommand={runCommand}
            />
          )}
          {tab === 'history' && <HistoryPanel entries={history} />}
        </main>
      </div>
    </div>
  );
}

export default App;
