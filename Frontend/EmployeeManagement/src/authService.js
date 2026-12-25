export const refreshAccessToken = async () => {

    console.log("Refresh function called!");

    const response = await fetch(
        "http://localhost:8080/employee/refresh",
        {
            method: "POST",
            credentials: "include"
        }
    );

    console.log("Refresh response status:", response.status);

    const data = await response.json();

    console.log("Refresh response data:", {
        name: data.name,
        email: data.email,
        message: data.message,
        hasToken: Boolean(data.token)
    });

    if (!response.ok) {
        throw new Error(data.message || "Unable to refresh token");
    }

    return data;
};
export const logoutEmployee = async () => {
    const response = await fetch(
        "http://localhost:8080/employee/logout",
        {
            method: "POST",
            credentials: "include"
        }
    );

    if (!response.ok) {
        throw new Error("Logout failed");
    }

    return await response.text();
};