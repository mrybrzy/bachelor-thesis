import {BrowserRouter, Navigate, Route, Routes} from "react-router-dom";
import {AuthContext, AuthProvider} from "./AuthContext";
import * as PropTypes from "prop-types";
import {Home} from "./Home";
import BudgetForm from "./BudgetForm";
import {useContext} from "react";
import Login from "./Login";
import Header from "./Header";
import Register from "./Register";
import BudgetListPage from "./BudgetListPage";

function ProtectedRoute({element, redirectTo}) {
    const {isAuthenticated} = useContext(AuthContext);
    return isAuthenticated ? element : <Navigate to={redirectTo}/>;
}

ProtectedRoute.propTypes = {
    element: PropTypes.element.isRequired,
    redirectTo: PropTypes.string.isRequired
};

export const ReactRouter = () => {
    return (
        <BrowserRouter>
            <Header/>
            <Header isLoggedIn={false}/>
            <Routes>
                <Route path="/login" element={<Login/>}/>
                <Route path="/register" element={<Register/>}/>
                <Route
                    path="/*"
                    element={
                        <AuthProvider>
                            <Header isLoggedIn={true}/>
                            <Routes>
                                <Route path="*" element={<Navigate to="/"/>}/>
                                <Route path="/" element={<ProtectedRoute element={<Home/>} redirectTo="/login"/>}/>
                                <Route path="/budget/create"
                                       element={<ProtectedRoute element={<BudgetForm/>} redirectTo="/login"/>}/>
                                <Route path="/expense"
                                       element={<ProtectedRoute element={<BudgetListPage type="expense"/>}
                                                                redirectTo="/login"/>}/>
                                <Route path="/saving"
                                       element={<ProtectedRoute element={<BudgetListPage type="saving"/>}
                                                                redirectTo="/login"/>}/>
                            </Routes>
                        </AuthProvider>
                    }
                />
            </Routes>
        </BrowserRouter>
    );
};
