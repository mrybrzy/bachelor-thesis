import React from "react";
import {BrowserRouter, Navigate, Route, Routes} from 'react-router-dom';
import {Login} from "./javaScript/Login";
import {Home} from "./javaScript/Home";

export const ReactRouter = () => {
    const isAuthenticated = () => {
        const token = localStorage.getItem('token');
        return token !== null;
    };

    return (
        <BrowserRouter>
            <Routes>
                <Route
                    path="/"
                    element={isAuthenticated() ? <Home/> : <Navigate to="/login"/>}
                />
                <Route path="/login" element={<Login/>}/>
            </Routes>
        </BrowserRouter>
    );
};
