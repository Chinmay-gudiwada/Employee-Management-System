
import React, { useEffect, useState } from 'react';
import Delete from './Delete';
import Update from './Update';

const Read = ({ role }) => {

    const [users, setUsers] = useState([]);
    const [selectedEmployee, setSelectedEmployee] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const[search,setSearch] =useState('')
   const[currentPage,setCurrentPage]=useState(1);
   const employeesPerPage=5;
   
    // Fetch all employees
    const fetchEmployee = async () => {

        try {
            setLoading(true);
            setError('');

            const token = localStorage.getItem("token");

            if (!token) {
                throw new Error("Please login again");
            }

            const response = await fetch('http://localhost:8080/employee', {
                method: "GET",
                headers: {
                    "Content-Type": "application/json",
                    "Authorization": `Bearer ${token}`
                }
            });

            if (!response.ok) {
                throw new Error("Unable to fetch employee details");
            }

            const data = await response.json();

            setUsers(data);

        } catch (err) {

            setError(err.message);
            console.error("Fetch error:", err);

        } finally {
            setLoading(false);
        }
    };

    // Fetch employees when component loads
    useEffect(() => {
        fetchEmployee();
    }, []);
 
   const filteredUsers=users.filter(user=>{
    return(
    user.name.toLowerCase().includes(search.toLowerCase())||
    user.email.toLowerCase().includes(search.toLowerCase())
    
   );
})
      const totalPages=Math.ceil(filteredUsers.length/employeesPerPage);
    const startIndex=(currentPage-1)* employeesPerPage;
    const currentEmployees=filteredUsers.slice(
        startIndex,
        startIndex+employeesPerPage
    );

    // Remove deleted employee from UI
    const handleDelete = (deleteId) => {
        setUsers(prevUsers =>
            prevUsers.filter(user => user.id !== deleteId)
        );
    };

    // Handle successful update
    const handleUpdate = () => {
        fetchEmployee();
        setSelectedEmployee(null);
    };

    return (
        <div className='w-full'>

            <h2 className='text-2xl font-semibold mb-4'>
                Employee Details
            </h2>
           <input 
            type='text'
            placeholder='Search by name or email...'
            value={search}
            onChange={(e)=>setSearch(e.target.value)}
            className='border rounded-lg px-4 py-2 w-full max-w-md mb-4'


           />

            {loading && (
                <p className='text-blue-600 p-3'>
                    Loading employees...
                </p>
            )}

            {error && (
                <p className='text-red-600 p-3'>
                    {error}
                </p>
            )}

            {!loading && !error && filteredUsers.length === 0 && (
                <p className='text-gray-600 p-3'>
                    No employees found.
                </p>
            )}

            {!loading && !error && filteredUsers.length > 0 && (

                <table className='border w-full m-2'>

                    <thead className='border'>
                        <tr className='border'>

                            <th className='border p-2'>Name</th>
                            <th className='border p-2'>Email</th>
                            <th className='border p-2'>Department</th>
                            <th className='border p-2'>Designation</th>

                            {role === 'ADMIN' && (
                                <>
                                    <th className='border p-2'>Salary</th>
                                    <th className='border p-2'>Update</th>
                                    <th className='border p-2'>Delete</th>
                                </>
                            )}

                        </tr>
                    </thead>

                    <tbody>

                        {currentEmployees.map(user => (

                            <tr className='border' key={user.id}>

                                <td className='border font-semibold p-2'>
                                    {user.name}
                                </td>

                                <td className='border font-semibold p-2'>
                                    {user.email}
                                </td>

                                <td className='border font-semibold p-2'>
                                    {user.department}
                                </td>

                                <td className='border font-semibold p-2'>
                                    {user.designation}
                                </td>

                                {role === 'ADMIN' && (
                                    <>

                                        <td className='border font-semibold p-2'>
                                            {user.salary}
                                        </td>

                                        <td className='border font-semibold p-2'>
                                            <Update
                                                employee={user}
                                                onEdit={() => setSelectedEmployee(user)}
                                            />
                                        </td>

                                        <td className='border font-semibold p-2'>
                                            <Delete
                                                id={user.id}
                                                onDelete={handleDelete}
                                            />
                                        </td>

                                    </>
                                )}

                            </tr>

                        ))}

                    </tbody>

                </table>
            )}

            {/* Update form outside the table */}
            {selectedEmployee && (

                <Update
                    key={selectedEmployee.id}
                    employee={selectedEmployee}
                    showForm={true}
                    onUpdate={handleUpdate}
                    onCancel={() => setSelectedEmployee(null)}
                />

            )}
           {filteredUsers.length > 0 && (
    <div className="flex justify-center items-center gap-4 mt-5">

        <button
            onClick={() => setCurrentPage(prev => prev - 1)}
            disabled={currentPage === 1}
            className="border px-4 py-2 rounded-lg disabled:opacity-40"
        >
            Previous
        </button>

        <span className="font-semibold">
            Page {currentPage} of {totalPages}
        </span>

        <button
            onClick={() => setCurrentPage(prev => prev + 1)}
            disabled={currentPage === totalPages}
            className="border px-4 py-2 rounded-lg disabled:opacity-40"
        >
            Next
        </button>

    </div>
)}
        </div>
    );
};

export default Read;
