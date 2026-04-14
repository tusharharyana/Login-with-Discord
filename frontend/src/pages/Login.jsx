
function Login() {

  const handleGoogleLogin = () => {
    window.location.href = "http://localhost:8080/auth/discord/login";
  };

  return (
    <div style={{ textAlign: "center", marginTop: "100px" }}>
      <h2>OAuth Practice</h2>

      <button onClick={handleGoogleLogin}>
        Login with Discord
      </button>
    </div>
  );
}

export default Login;