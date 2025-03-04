import React from "react";
import {BrowserRouter, Route, Routes} from 'react-router-dom'
import App from './App'
import {Home} from "./javaScript/Home";




export const ReactRouter = () => {
    return (
        <BrowserRouter>
            <Routes>
                <Route path="/" element={<App/>}/>
            </Routes>
        </BrowserRouter>
    )
}