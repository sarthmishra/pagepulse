import React from 'react'
import ReactDOM from 'react-dom/client'
import App from './App.jsx'
import './index.css'

// FUNCTION CALL: ReactDOM.createRoot(...).render(...) - finds the <div id="root"> from
// index.html and mounts our <App /> component tree inside it. This is the React 18 API
// (replaces the older ReactDOM.render from React 17 and earlier).
ReactDOM.createRoot(document.getElementById('root')).render(
  <React.StrictMode>
    <App />
  </React.StrictMode>,
)
