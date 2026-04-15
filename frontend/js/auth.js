// 1. Define where our backend lives
const API_BASE_URL = "http://localhost:8080";

// 2. Grab the form element from the HTML
const loginForm = document.getElementById("loginForm");

// 3. Listen for the submit action
if (loginForm) {
    loginForm.addEventListener("submit", async function(event) {
        
        // Prevent the form from refreshing the page! We want to handle this silently in the background.
        event.preventDefault();

        // Grab the values the user typed in
        const emailValue = document.getElementById("email").value;
        const passwordValue = document.getElementById("password").value;

        // Build the payload exactly how Spring Boot expects it (matching our AuthRequest DTO)
        const loginData = {
            email: emailValue,
            password: passwordValue
        };

        try {
            // 4. Make the HTTP Request
            const response = await fetch(`${API_BASE_URL}/auth/login`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json"
                },
                body: JSON.stringify(loginData)
            });

            // 5. Check if Spring Boot said yes or no
            if (response.ok) {
                // Success! Extract the JSON (which contains our token)
                const data = await response.json();
                
                // Save the token to the browser's permanent memory
                localStorage.setItem("jwt_token", data.jwtToken);
                
                alert("Login Successful! Your token is safely stored.");
                
                // Redirect them to the dashboard (we will build this file later)
                window.location.href = "dashboard.html";
            } else {
                // The password was wrong or email wasn't found
                const errorMessage = await response.text();
                alert("Login Failed: " + errorMessage);
            }
            
        } catch (error) {
            console.error("Network Error:", error);
            alert("Could not connect to the server. Is Spring Boot running?");
        }
    });
}