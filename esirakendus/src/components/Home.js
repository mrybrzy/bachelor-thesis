import React, {useCallback, useEffect, useState} from "react";
import SearchBar from "./SearchBar";
import {Alert, Button, Col, Container, Row, Spinner,} from "react-bootstrap";
import {displayErrorMessage, getRequest, getUser} from "../authentication/Auth";
import PieChart from "../chart/PieChart";
import DoubleBarChart from "../chart/DoubleBarChart";
import {useTranslation} from "react-i18next";

export const Home = () => {
    const {t, ready} = useTranslation();
    const [pieErrorMessage, setPieErrorMessage] = useState("");
    const [barErrorMessage, setBarErrorMessage] = useState("");
    const [viewType, setViewType] = useState("expense");
    const [startDate] = useState(() => {
        const date = new Date();
        date.setDate(1);
        return date.toISOString().split("T")[0];
    });
    const [endDate] = useState(() => {
        const date = new Date();
        date.setMonth(date.getMonth() + 1);
        date.setDate(0);
        return date.toISOString().split("T")[0];
    });
    const [authUser, setAuthUser] = useState(null);
    const [doubleBarChartDataExpense, setDoubleBarChartDataExpense] = useState([]);
    const [doubleBarChartDataSaving, setDoubleBarChartDataSaving] = useState([]);
    const [pieChartDataExpense, setPieChartDataExpense] = useState([]);
    const [pieChartDataSaving, setPieChartDataSaving] = useState([]);
    const [loading, setLoading] = useState(true);
    const [searchParams, setSearchParams] = useState({
        categoryId: "",
        startDate,
        endDate,
    });

    const fetchBudgets = useCallback(async () => {
        setLoading(true);
        setPieErrorMessage("");
        setBarErrorMessage("");

        try {
            const {startDate, endDate} = searchParams;

            const buildUrlWithParams = (basePath) => {
                const params = new URLSearchParams({
                    startDate,
                    endDate,
                });
                return `${basePath}?${params.toString()}`;
            };

            const fetchPieChartData = async (budgetType) => {
                const url = buildUrlWithParams(`/api/report/pie-chart/${budgetType}`);
                const response = await getRequest(url);

                if (response?.error) {
                    setPieErrorMessage(response.error);
                    return [];
                }

                return response.data || [];
            };

            const fetchDoubleBarChartData = async (budgetType) => {
                const url = buildUrlWithParams(`/api/report/double-bar-chart/${budgetType}`);
                const response = await getRequest(url);
                console.log(response)

                if (response?.error) {
                    setBarErrorMessage(response.error);
                    return [];
                }

                return response.data || [];
            };

            const [
                expensePie, savingPie,
                expenseBar, savingBar
            ] = await Promise.all([
                fetchPieChartData("expense"),
                fetchPieChartData("saving"),
                fetchDoubleBarChartData("expense"),
                fetchDoubleBarChartData("saving"),
            ]);

            setPieChartDataExpense(expensePie);
            setPieChartDataSaving(savingPie);
            setDoubleBarChartDataExpense(expenseBar);
            setDoubleBarChartDataSaving(savingBar);

        } catch (error) {
            console.error("Error fetching data:", error);
        } finally {
            setLoading(false);
        }
    }, [searchParams]);


    useEffect(() => {
        const clear = displayErrorMessage(pieErrorMessage, setPieErrorMessage);
        return clear;
    }, [pieErrorMessage]);

    useEffect(() => {
        const fetchUser = async () => {
            const user = await getUser();
            setAuthUser(user);
        };
        fetchUser();
    }, []);

    useEffect(() => {
        fetchBudgets();
    }, [fetchBudgets, searchParams]);
    if (!ready) return null;

    const handleSearchParamsChange = (newParams) => {
        setSearchParams(newParams);
    };

    if (loading) {
        return (
            <Container className="d-flex justify-content-center">
                <Spinner animation="border" variant="primary"/>
            </Container>
        );
    }

    return (
        <Container>
            <h1>{t("hello")} {authUser ? authUser.toString() : "Loading..."}</h1>
            <SearchBar onSearch={handleSearchParamsChange} currentParams={searchParams} dates={true}/>

            {(pieErrorMessage.length !== 0 && barErrorMessage.length !== 0 && pieErrorMessage === barErrorMessage) ? (
                <Alert variant="danger" className="w-100 mt-2">
                    {pieErrorMessage}
                </Alert>
            ) : (
                <>
                    <Row className="my-3">
                        <Col className="d-flex justify-content-center">
                            <div className="d-flex gap-2">
                                <Button
                                    variant={viewType === "expense" ? "primary" : "outline-primary"}
                                    onClick={() => setViewType("expense")}
                                >
                                    {t("budget.expense")}
                                </Button>
                                <Button
                                    variant={viewType === "saving" ? "success" : "outline-success"}
                                    onClick={() => setViewType("saving")}
                                >
                                    {t("budget.saving")}
                                </Button>
                            </div>
                        </Col>
                    </Row>

                    <Row className="justify-content-center mt-4">
                        <Col lg={4} md={12} className="d-flex flex-column align-items-center">
                            {pieErrorMessage ? (
                                <Alert variant="danger" className="w-100 mt-2">
                                    {pieErrorMessage}
                                </Alert>
                            ) : (
                                <>
                                    <PieChart
                                        pieChartData={viewType === "expense" ? pieChartDataExpense : pieChartDataSaving}
                                        budgetType={viewType}
                                    />
                                </>
                            )}
                        </Col>

                        {(((doubleBarChartDataExpense.length > 0 && viewType === 'expense') ||
                                (doubleBarChartDataSaving.length > 0 && viewType === 'saving')) &&
                            ((viewType === 'expense' && pieChartDataExpense.length > 0) ||
                                (viewType === 'saving' && pieChartDataSaving.length > 0))) && (
                            <Col lg={8} md={12} className="d-flex flex-column align-items-center">
                                {barErrorMessage ? (
                                    <Alert variant="danger" className="w-100 mt-2">
                                        {barErrorMessage}
                                    </Alert>
                                ) : (
                                    <>
                                        <DoubleBarChart
                                            budgetData={viewType === "expense" ? doubleBarChartDataExpense : doubleBarChartDataSaving}
                                        />
                                    </>
                                )}
                            </Col>
                        )}
                    </Row>

                </>
            )}
        </Container>
    );

};
