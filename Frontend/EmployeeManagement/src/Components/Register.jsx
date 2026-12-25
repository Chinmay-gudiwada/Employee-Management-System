import React, { useState} from 'react'
import {useNavigate,Link} from 'react-router-dom'
const Register = () => {
 const[user,setUser]=useState({
    name:'',
    email:'',
    password:''
 })
 const[message,setMessage]=useState(null)
 const navigate=useNavigate();
 const handleSubmit=async (e)=>{
    e.preventDefault();
    try{
        const response=await fetch("http://localhost:8080/employee/register",{
            method:"POST",
            headers:{
            "Content-Type":"Application/JSON"},
            body:JSON.stringify(user)
        })
        const data= await response.text();
        setMessage(data);

if (response.ok && data.toLowerCase().includes("successful")) {
    navigate("/login");
}
    }
      catch(err){
        console.log("err: ",err);
        setMessage("Something went wrng....");
    }
 }


  return (
    <div>
     <form className='flex justify-center items-center p-4 text-base min-h-screen bg-gray-200' method='POST' onSubmit={handleSubmit}>
        <div className='w-full shadow-lg max-w-md rounded-xl bg-white'>
        <div className='p-6'>
        <h3 className='text-3xl p-3 rounded-xl w-full text-center font-semibold'> Register </h3>
        <div>
          <label className='text-gray-700 text-xl mb-1 block'> Name: </label>
          <input  className='border rounded-xl mb-2 px-2 py-2 w-full' type='name'  placeholder='Enter name ' value={user.name} 
          onChange={(e)=>setUser({...user,name:e.target.value})}/>
          </div>
          <div>
          <label className='text-gray-700 text-xl mb-1 block'> Email: </label>
          <input className='border rounded-xl mb-2 px-2 py-2 w-full' type='email' placeholder='Enter email' value={user.email}
           onChange={(e)=>setUser({...user,email:e.target.value})} />
          </div>
          <div> 
          <label> Password: </label>
          <input className='border rounded-xl mb-2 px-2 py-2 w-full' type='password'placeholder='Enter password' 
          value={user.password} onChange={(e)=>setUser({...user,password:e.target.value})} />
          </div>
          <div className='flex gap-3'>
          <Link to='/login' className='border bg-blue-300 rounded-xl w-1/2 text-center py-1 text-xl cursor-pointer' type='button'>Login</Link>
           <button className='border bg-green-300 rounded-xl w-full py-1 text-xl cursor-pointer' type='submit'>Register</button>
           </div>
           <div>
           <p>
           {message}
           </p>

          </div>
          </div>
        </div>
          </form>
    
    </div>
  )
}

export default Register