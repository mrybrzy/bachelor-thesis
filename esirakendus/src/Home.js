import React, {useCallback, useEffect, useState} from "react";
import SearchBar from "./SearchBar";
import {Alert, Container, Spinner} from "react-bootstrap";
import {Pie} from "react-chartjs-2";
import {ArcElement, Chart as ChartJS, Legend, Title, Tooltip} from 'chart.js';
import ChartDataLabels from 'chartjs-plugin-datalabels';
import {getRequest} from "./Auth";

ChartJS.register(ArcElement, Tooltip, Legend, Title, ChartDataLabels);

export const Home = () => {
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
    const [pieChartData, setPieChartData] = useState([])
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState(null);
    const [searchParams, setSearchParams] = useState({
        categoryId: '',
        startDate,
        endDate
    });
    const fetchBudgets = useCallback(async () => {
        setLoading(true);
        try {
            const {categoryId, startDate, endDate} = searchParams;
            const params = new URLSearchParams();
            if (categoryId) params.append("categoryId", categoryId);
            if (startDate) params.append("startDate", startDate);
            if (endDate) params.append("endDate", endDate);

            const url = `/api/report/pie-chart?${params.toString()}`;
            const response = await getRequest(url);
            console.log('Response:', response);

            if (response.status === 201) {
                setPieChartData(response.data)
            } else {
                setError("Failed to load pie chart data.");
            }
        } catch (error) {
            console.error("Error fetching data:", error);
            setError("Error fetching budgets. Please try again later.");
        } finally {
            setLoading(false);
        }
    }, [searchParams]);


    useEffect(() => {
        fetchBudgets();
    }, [searchParams, fetchBudgets]);
    const handleSearchParamsChange = (newParams) => {
        setSearchParams(newParams);
    };

    const pieData = {
        labels: (pieChartData || []).map(item => `${item.categoryName} `),
        datasets: [
            {
                data: (pieChartData || []).map(item => item.percent),
                backgroundColor: (pieChartData || []).map(item => item.color),
                hoverBackgroundColor: (pieChartData || []).map(item => item.color),
            },
        ],
    };
    const convertToEmoji = (unicode) => {
        return unicode ? String.fromCodePoint(parseInt(unicode, 16)) : "";
    };

    if (loading) {
        return (
            <Container className="d-flex justify-content-center">
                <Spinner animation="border" variant="primary"/>
            </Container>
        );
    }

    if (error) {
        return <Alert variant="danger">{error}</Alert>;
    }
    return (
        <Container>
            <SearchBar
                onSearch={handleSearchParamsChange}
                currentParams={searchParams}
            />
            <div>
                <h2>Pie Chart</h2>
                <Pie
                    data={pieData}
                    options={{
                        responsive: true,
                        plugins: {
                            title: {
                                display: true,
                                text: 'Pie Chart Title',
                            },
                            tooltip: {
                                enabled: true,
                            },
                            legend: {
                                position: 'top',
                                labels: {
                                    generateLabels: (chart) => {
                                        const originalLabels = chart.data.labels || [];
                                        return originalLabels.map((label, index) => {
                                            const category = pieChartData[index];
                                            const total = pieChartData[index].total
                                            return {
                                                text: `${convertToEmoji(category.emojiUnicodeRepresentation)} ${category.categoryName}: ${total}€`,   //todo total not right
                                                fillStyle: category.color,
                                            };
                                        });
                                    },
                                    font: {
                                        size: 14,
                                    },
                                },
                            },
                            datalabels: {
                                formatter: (value, context) => {
                                    const dataIndex = context.dataIndex;
                                    const category = pieChartData[dataIndex];
                                    return `${convertToEmoji(category.emojiUnicodeRepresentation)} ${category.categoryName}: ${value}%`;
                                },
                                color: 'white',
                                font: {
                                    weight: 'bold',
                                    size: 14,
                                },
                                padding: 10,
                            },
                        },
                    }}
                />
            </div>
        </Container>
    );
};
