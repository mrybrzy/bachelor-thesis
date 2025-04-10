import React from "react";
import { Pie } from "react-chartjs-2";
import { ArcElement, Chart as ChartJS, Legend, Title, Tooltip } from "chart.js";
import ChartDataLabels from "chartjs-plugin-datalabels";
import { Col, Container, Row, Button } from "react-bootstrap";
import {useNavigate} from "react-router-dom";

ChartJS.register(ArcElement, Tooltip, Legend, Title, ChartDataLabels);

const PieChart = ({ pieChartData }) => {
    const MIN_PERCENTAGE = 5;
    const navigate = useNavigate();

    if (!pieChartData || pieChartData.length === 0) {
        return (
            <Container className="text-center">
                <div style={{ fontSize: "50px" }}>
                    <span role="img" aria-label="sad-face">😞</span>
                </div>
                <p style={{ fontSize: "18px", fontWeight: "bold", color: "#555" }}>
                    Oops! It looks like there's no data to display.
                </p>
                <p style={{ fontSize: "16px", color: "#777" }}>
                    You can create budgets to see the chart
                </p>
                <Button variant="primary" onClick={() => navigate("/budget/create")}>
                    Create Budget
                </Button>
            </Container>
        );
    }

    const adjustedData = pieChartData.map(item => ({
        ...item,
        adjustedPercent: item.percent < MIN_PERCENTAGE ? MIN_PERCENTAGE : item.percent
    }));

    const totalBudget = adjustedData.reduce((sum, item) => sum + item.totalForBudget, 0);

    const pieData = {
        labels: adjustedData.map(item => `${item.categoryName}`),
        datasets: [
            {
                data: adjustedData.map(item => item.adjustedPercent),
                backgroundColor: adjustedData.map(item => item.color),
                hoverBackgroundColor: adjustedData.map(item => item.color),
            },
        ],
    };

    const convertToEmoji = (unicode) => {
        return unicode ? String.fromCodePoint(parseInt(unicode, 16)) : "";
    };

    return (
        <Container>
            <Row>
                <Col>
                    <div className="chart-container" style={{ height: "400px", width: "100%" }}>
                        <Pie
                            data={pieData}
                            options={{
                                responsive: true,
                                maintainAspectRatio: false,
                                plugins: {
                                    title: {
                                        display: true,
                                        text: `Total: ${totalBudget}€`,
                                        position: 'top',
                                        font: {
                                            size: 16,
                                            weight: 'bold',
                                        },
                                    },
                                    tooltip: {
                                        enabled: true,
                                        callbacks: {
                                            label: (tooltipItem) => {
                                                const category = adjustedData[tooltipItem.dataIndex];
                                                if (category.percent < MIN_PERCENTAGE) {
                                                    return `< ${MIN_PERCENTAGE}% (${category.totalForBudget}€)`;
                                                }
                                                return `${category.percent}% (${category.totalForBudget}€)`;
                                            },
                                        },
                                    },
                                    legend: {
                                        display: false,
                                    },
                                    datalabels: {
                                        formatter: (value, context) => {
                                            const category = adjustedData[context.dataIndex];
                                            if (category.percent >= MIN_PERCENTAGE) {
                                                return `${convertToEmoji(category.emojiUnicodeRepresentation)} ${category.percent}%`;
                                            }
                                            return '';
                                        },
                                        color: "#090909",
                                        font: {
                                            weight: "bold",
                                            size: 14,
                                        },
                                        anchor: "center",
                                        align: "center",
                                        padding: 35,
                                    },
                                },
                                cutout: '60%',
                            }}
                        />
                    </div>
                </Col>
            </Row>
            <Container className="row justify-content-center mt-3">
                <Col className="col-12 col-md-8 text-center">
                    <div className="d-flex justify-content-center flex-wrap">
                        {adjustedData.map((category, index) => (
                            <div key={index} className="d-flex align-items-center m-2">
                                <span
                                    className="rounded-circle"
                                    style={{
                                        width: "20px",
                                        height: "20px",
                                        backgroundColor: category.color,
                                        marginRight: "8px",
                                    }}
                                />
                                <span>{`${convertToEmoji(category.emojiUnicodeRepresentation)} ${category.categoryName}: ${category.totalForBudget}€`}</span>
                            </div>
                        ))}
                    </div>
                </Col>
            </Container>
        </Container>
    );
};

export default PieChart;
