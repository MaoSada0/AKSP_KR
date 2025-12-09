import React from 'react';
import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import './App.css';
import BucketList from './components/BucketList';
import CreateBucket from './components/CreateBucket';
import BucketDetails from './components/BucketDetails';
import SharedBucket from './components/SharedBucket';

function App() {
  return (
    <Router>
      <div className="App">
        <header className="header">
          <h1>📚 Student Materials</h1>
          <p>Платформа для обмена материалами между студентами и преподавателями</p>
          <nav className="nav-links">
            <Link to="/">Все бакеты</Link>
            <Link to="/create">Создать бакет</Link>
          </nav>
        </header>

        <Routes>
          <Route path="/" element={<BucketList />} />
          <Route path="/create" element={<CreateBucket />} />
          <Route path="/bucket/:id" element={<BucketDetails />} />
          <Route path="/share/:shareLink" element={<SharedBucket />} />
        </Routes>
      </div>
    </Router>
  );
}

export default App;


