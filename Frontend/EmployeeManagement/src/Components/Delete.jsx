
import React, { useState } from 'react';

const Delete = ({ id, onDelete }) => {

    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const handleDelete = async () => {

        // Ask confirmation before deleting
        const confirmed = window.confirm(
            "Are you sure you want to delete this employee?"
        );

        if (!confirmed) {
            return;
        }

        try {

            setLoading(true);
            setError('');

            const token = localStorage.getItem("token");

            if (!token) {
                throw new Error("Please login again.");
            }

            const response = await fetch(
                `http://localhost:8080/employee/${id}`,
                {
                    method: "DELETE",
                    headers: {
                        "Authorization": `Bearer ${token}`
                    }
                }
            );

            const data = await response.text();

            if (!response.ok) {
                throw new Error(
                    data || "Unable to delete employee details"
                );
            }

            // Update parent component after successful deletion
            onDelete(id);

        } catch (err) {

            console.error("Delete failed:", err);
            setError(err.message);

        } finally {
            setLoading(false);
        }
    };

    return (
        <div>

            <button
                type="button"
                className="rounded-lg bg-red-500 text-white px-2 py-1 m-2 disabled:opacity-50"
                onClick={handleDelete}
                disabled={loading}
            >
                {loading ? "Deleting..." : "Delete"}
            </button>

            {error && (
                <p className="text-red-600 text-sm">
                    {error}
                </p>
            )}

        </div>
    );
};

export default Delete;
