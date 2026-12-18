import { BrowserRouter, Routes, Navigate, Route } from 'react-router-dom'
import CodeEditor from './components/CodeEditor.tsx'
import './App.css'


function App() {
  const TEST_PROJECT_ID = "c9085c69-11a2-4b4d-9dec-3be302158e3b";

  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<Navigate to={`/project/${TEST_PROJECT_ID}`} replace />} />
        <Route path="/project/:projectId" element={<CodeEditor />} />
      </Routes>
    </BrowserRouter> 
  );
}

export default App
