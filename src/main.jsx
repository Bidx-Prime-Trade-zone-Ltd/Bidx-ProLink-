import React from 'react';
import { createRoot } from 'react-dom/client';
import App from './App.jsx';
import './styles.css';

// ProLink is distributed as a Google Play app, not an installable PWA.
// Retire service workers and their old offline caches for users who previously
// saved the website to their home screen. The hosted site remains the app's
// content/API origin and is still loaded by the native Android WebView.
if ('serviceWorker' in navigator) {
  navigator.serviceWorker.getRegistrations()
    .then((registrations) => Promise.all(registrations.map((registration) => registration.unregister())))
    .catch((error) => console.warn('[ProLink] Could not retire old service workers:', error));
}
if ('caches' in window) {
  caches.keys()
    .then((keys) => Promise.all(keys
      .filter((key) => key.startsWith('bidx-prolink-'))
      .map((key) => caches.delete(key))))
    .catch((error) => console.warn('[ProLink] Could not clear old PWA caches:', error));
}

createRoot(document.getElementById('root')).render(
  <React.StrictMode><App /></React.StrictMode>
);