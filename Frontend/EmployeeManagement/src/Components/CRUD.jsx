import React, { use, useState } from 'react'
import Create from './Create';
import Read from './Read';


const CRUD = ({user}) => {

       const [showForm,setShowForm]=useState(false);
       const[details,setDetails]=useState(false);
      
    const handleCreate=()=>{
      setShowForm(true); 
      setDetails(false);

    }
     const handleGet=()=>{
      setShowForm(false);
      setDetails(true); 

      
    }
 
       
  return (
    <div >
    <div className='flex flex-col'>
        <div>
        {user?.role=='ADMIN' && (
        <button className='border bg-green-300  rounded-xl p-1 text-xl mr-2 mb-2  hover:bg-cyan-700 cursor-pointer' onClick={handleCreate} > Create </button>)}
        </div>
        <div>
         <button className='border bg-green-300 rounded-xl p-1 text-xl hover:bg-cyan-700 cursor-pointer' onClick={handleGet}  > Get </button>
         </div>
         
      
    </div>
    {showForm && user?.role=='ADMIN' && <Create role={user.role}/>}
    {details && (<Read role={user?.role}/>)}


    </div>
  )
}
export default CRUD