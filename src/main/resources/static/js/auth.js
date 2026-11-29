
document.addEventListener("DOMContentLoaded", function () {

    // Common Validation
    function isValidEmail(email) {
        const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
        return emailPattern.test(email);
    }

    function showMessage(messageElement, text, color) {
        messageElement.style.color = color;
        messageElement.textContent = text;
    }

    // LOGIN
    const loginForm = document.getElementById("loginForm");

    if (loginForm) {
        loginForm.addEventListener("submit", async function (event) {

            event.preventDefault();

            const email = document.getElementById("email").value.trim();
            const password = document.getElementById("password").value;
            const message = document.getElementById("message");
            const button = loginForm.querySelector("button[type='submit']");

            // Login Validation
            if (!email || !password) {
                showMessage(message, "Please fill all fields!", "red");
                return;
            }

            if (!isValidEmail(email)) {
                showMessage(message, "Please enter a valid email!", "red");
                return;
            }

            try {
                button.disabled = true;
                button.textContent = "Logging in...";

                const response = await fetch("/api/users/login", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({ email, password })
                });

                const data = await response.json();

                if (response.ok) {
                    localStorage.setItem("token", data.token);

                    showMessage(message, "Login successful!", "green");

                    window.location.href = "/dashboard";

                } else {
                    showMessage(
                        message,
                        data.message || "Invalid email or password!",
                        "red"
                    );
                }

            } catch (error) {
                showMessage(message, "Server connection failed!", "red");
                console.error(error);

            } finally {
                button.disabled = false;
                button.textContent = "Login";
            }
        });
    }

    // REGISTRATION
    const registerForm = document.getElementById("registerForm");

    if (registerForm) {
        registerForm.addEventListener("submit", async function (event) {

            event.preventDefault();

            const fullName = document.getElementById("fullName").value.trim();
            const email = document.getElementById("email").value.trim();
            const password = document.getElementById("password").value;
            const message = document.getElementById("message");
            const button = registerForm.querySelector("button[type='submit']");

            // Registration Validation
            if (!fullName || !email || !password) {
                showMessage(message, "Please fill all fields!", "red");
                return;
            }

            if (!isValidEmail(email)) {
                showMessage(message, "Please enter a valid email!", "red");
                return;
            }

            if (password.length < 6) {
                showMessage(
                    message,
                    "Password must contain at least 6 characters!",
                    "red"
                );
                return;
            }

            try {
                button.disabled = true;
                button.textContent = "Creating Account...";

                const response = await fetch("/api/users/register", {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json"
                    },
                    body: JSON.stringify({ fullName, email, password })
                });

                const data = await response.text();

                if (response.ok) {
                    showMessage(message, data, "green");
                    registerForm.reset();

                } else {
                    showMessage(message, data || "Registration failed!", "red");
                }

            } catch (error) {
                showMessage(message, "Server connection failed!", "red");
                console.error(error);

            } finally {
                button.disabled = false;
                button.textContent = "Create Account";
            }
        });
    }

});
