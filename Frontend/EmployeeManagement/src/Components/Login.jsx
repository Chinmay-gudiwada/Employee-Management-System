import React, { useState } from 'react'
import { Link ,useNavigate} from 'react-router-dom'

const Login = () => {
    const[user,setUser]=useState({
        email:'',
        password:''
    })
    const navigate=useNavigate();
    const[message,setMessage]=useState(null);
    const handleSubmit= async (e)=>{
          e.preventDefault();
    try{
        const response=await fetch("http://localhost:8080/employee/login",{
            method:"POST",
            credentials:"include",
            headers:{
            "Content-Type":"application/json"},
            body:JSON.stringify(user)
        })
        const data= await response.json();
        setMessage(data.message);

if (response.ok && data.message?.toLowerCase().includes("successful")) {
  localStorage.setItem("token",data.token);
   localStorage.setItem("user", JSON.stringify({
                name: data.name,
                email: data.email
            }));
    navigate("/dashboard");
    
}
    }
      catch(err){
        console.log("err: ",err);
        setMessage("Invalid credentials..");
    }
    }
  return (
    <div>
       <form className='flex justify-center items-center p-4 text-base min-h-screen bg-gray-200' method='POST' onSubmit={handleSubmit}>
           <div className='w-full shadow-lg max-w-md rounded-xl bg-white' >
           <div className='p-6'>
           <h2 className='text-3xl p-3 rounded-xl w-full text-center font-semibold' >Login </h2>
               <div>
          <label className='text-gray-700 text-xl mb-1 block'> Email: </label>
          <input className='border rounded-xl mb-2 px-2 py-2 w-full' type='email' placeholder='Enter email' value={user.email}
           onChange={(e)=>setUser({...user,email:e.target.value})} />
          </div>
          <div> 
          <label className='text-gray-700 text-xl mb-1 block' > Password: </label>
          <input className='border rounded-xl mb-2 px-2 py-2 w-full' type='password'placeholder='Enter password' 
          value={user.password} onChange={(e)=>setUser({...user,password:e.target.value})} />
          </div>
          <div>
            <p> <Link to='/register'>  New User? <u>Create account</u> </Link></p>
          </div>
          <div className='flex gap-3 mt-2 shadow-none'>
            <button className='border bg-green-400 rounded-xl w-1/2 text-center py-1 text-xl cursor-pointer hover:bg-green-700 shadow-md transition duration-200' type='submit'>Login</button>
            <button  
            className='border bg-gray-200 rounded-xl w-1/2 text-center py-1 text-xl cursor-pointer'
            type="button"
    onClick={() => {
        setUser({ email: '', password: '' });
        setMessage(null)
        }} > Cancel</button>
          </div>
                   <div className="mt-3 text-center">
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

export default Login