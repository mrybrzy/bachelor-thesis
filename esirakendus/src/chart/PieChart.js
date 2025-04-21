import React from "react";
import {Cell, Legend, Pie, PieChart as RechartsPieChart, ResponsiveContainer, Tooltip} from "recharts";
import {Button, Col, Container, OverlayTrigger, Row, Tooltip as BootstrapTooltip} from "react-bootstrap";
import {useNavigate} from "react-router-dom";
import {convertToEmoji} from "../authentication/Auth";
import {useTranslation} from "react-i18next";
import {QuestionCircle} from "react-bootstrap-icons";

const PieChart = ({pieChartData, budgetType}) => {
    const MIN_PERCENTAGE = 5;
    const navigate = useNavigate();
    const {t, ready} = useTranslation();

    if (!pieChartData || pieChartData.length === 0) {
        return (
            <Container className="text-center">
                <div style={{fontSize: "50px"}}>
                    <span role="img" aria-label="sad-face">😞</span>
                </div>
                <p style={{fontSize: "18px", fontWeight: "bold", color: "#555"}}>
                    {t("noData.title")}
                </p>
                <p style={{fontSize: "16px", color: "#777"}}>
                    {t("noData.subtitle")}
                </p>
                <Button variant="primary" onClick={() => navigate(`/budget/create?type=${budgetType}`)}>
                    {t("noData.button")}
                </Button>
            </Container>
        );
    }

    const adjustedData = pieChartData.map(item => ({
        ...item,
        adjustedPercent: item.percent < MIN_PERCENTAGE ? MIN_PERCENTAGE : item.percent
    }));

    const totalBudget = adjustedData.reduce((sum, item) => sum + item.totalForBudget, 0);

    const pieData = adjustedData.map(item => ({
        name: t(`category.${item.categoryId}`, {defaultValue: item.categoryName}),
        value: item.adjustedPercent,
        originalPercent: item.percent,
        total: item.totalForBudget,
        emoji: convertToEmoji(item.emojiUnicodeRepresentation),
        color: item.color,
    }));
    if (!ready) return null;

    const renderCustomizedLabel = ({cx, cy, midAngle, innerRadius, outerRadius, index}) => {
        const RADIAN = Math.PI / 180;
        const radius = innerRadius + (outerRadius - innerRadius) * 0.5;
        const x = cx + radius * Math.cos(-midAngle * RADIAN);
        const y = cy + radius * Math.sin(-midAngle * RADIAN);

        const category = pieData[index];
        if (category.originalPercent < MIN_PERCENTAGE) return null;

        return (
            <text x={x} y={y} fill="#090909" textAnchor="middle" dominantBaseline="central" fontSize={14}
                  fontWeight="bold">
                {`${category.emoji} ${category.originalPercent}%`}
            </text>
        );
    };

    const CustomTooltip = ({active, payload}) => {
        if (active && payload && payload.length) {
            const item = payload[0].payload;
            return (
                <div
                    style={{
                        background: "#fff",
                        padding: "10px 14px",
                        borderRadius: "8px",
                        border: "1px solid #ccc",
                        boxShadow: "0 2px 8px rgba(0,0,0,0.1)",
                        color: "#000"
                    }}
                >
                    <strong>{item.name}</strong><br/>
                    {item.originalPercent}% ({item.total}€)
                </div>
            );
        }
        return null;
    };

    return (
        <Container>
            <h2 className="text-center d-flex align-items-center justify-content-center gap-2">
                {t("tooltip.pieChartTitle")}
                <OverlayTrigger
                    placement="top"
                    overlay={
                        <BootstrapTooltip>
                            {t("tooltip.pieChartDescription")}
                        </BootstrapTooltip>
                    }
                >
                    <button
                        type="button"
                        className="btn btn-link p-0 border-0 align-middle"
                        style={{cursor: "pointer"}}
                    >
                        <QuestionCircle size={20}/>
                    </button>
                </OverlayTrigger>
            </h2>
            <Row className="justify-content-center text-center mb-2">
                <Col>
                    <div style={{fontWeight: "bold", fontSize: "20px"}}>
                        {t("chart.pie.totalBudget")}: {totalBudget}€
                    </div>
                </Col>
            </Row>
            <Row>
                <Col xs={12}>
                    <div style={{width: "100%", height: "600px", minHeight: "400px"}}>
                        <ResponsiveContainer width="100%" height="100%">
                            <RechartsPieChart>
                                <Pie
                                    data={pieData}
                                    dataKey="value"
                                    nameKey="name"
                                    cx="50%"
                                    cy="50%"
                                    innerRadius={90}
                                    outerRadius={150}
                                    labelLine={false}
                                    label={renderCustomizedLabel}
                                >
                                    {pieData.map((entry, index) => (
                                        <Cell key={`cell-${index}`} fill={entry.color}/>
                                    ))}
                                </Pie>
                                <Tooltip content={<CustomTooltip/>}/>
                                <Legend
                                    layout="vertical"
                                    verticalAlign="top"
                                    align="center"
                                    iconType="circle"
                                    formatter={(value, entry, index) => {
                                        const cat = pieData.find(c => c.name === value);
                                        return (
                                            <span style={{color: "#000"}}>
                                                {`${cat.emoji} ${value}: ${cat.total}€`}
                                            </span>
                                        );
                                    }}
                                    wrapperStyle={{
                                        display: 'flex',
                                        flexDirection: 'column',
                                        justifyContent: 'center',
                                        alignItems: 'center',
                                        width: 'auto',
                                        padding: '10px 0'
                                    }}
                                />
                            </RechartsPieChart>
                        </ResponsiveContainer>
                    </div>
                </Col>
            </Row>
        </Container>
    );
};

export default PieChart;
