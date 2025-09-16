import React, { useContext } from 'react';
import { Link } from 'react-router-dom';
import { AuthContext } from '../context/AuthContext';
import '../styles/Navbar.css';

const Navbar = () => {
  const { isLoggedIn, logout, isLoading } = useContext(AuthContext);

  // Show loading state while checking authentication
  if (isLoading) {
    return (
      <header>
        <Link to="#" className="logo">
          EZBID
        </Link>
        <nav className="right-side">
          <div className="menu">
            <span className="menu-item">Loading...</span>
          </div>
        </nav>
        <div className="header-bg"></div>
        <div className="header-bg-black"></div>
      </header>
    );
  }

  return (
    <header>
      <Link to="#" className="logo">
        EZBID
      </Link>
      <nav className="right-side">
        <div className="menu">
          <Link to={isLoggedIn ? "/beranda_login" : "/"} className="menu-item">
            Beranda
          </Link>
          <Link to="/titip_jual" className="menu-item">
            Titip Jual
          </Link>
          <Link to="/FAQ" className="menu-item">
            FAQ
          </Link>
        </div>
        {isLoggedIn ? (
          <div className="auth">
            <Link to="/notif">
              <img src="/Bell.svg" alt="Notifikasi" className="notif" />
            </Link>
            <Link to="/ProfileSettings">
              <img src="/account_circle.svg" alt="Profil" className="profil" />
            </Link>
            <button onClick={logout} className="logout-btn">Logout</button>
          </div>
        ) : (
          <div className="auth">
            <Link to="/login" className="login-btn">
              Login
            </Link>
            <Link to="/signin" className="signup-btn">
              Sign Up
            </Link>
          </div>
        )}
      </nav>
      <div className="header-bg"></div>
      <div className="header-bg-black"></div>
    </header>
  );
};

export default Navbar; 