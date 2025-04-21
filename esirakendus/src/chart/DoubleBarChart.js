import React from 'react';
import {Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis} from 'recharts';
import {useTranslation} from 'react-i18next';
import {convertToEmoji} from '../authentication/Auth';
import {Container, OverlayTrigger, Tooltip as BootstrapTooltip} from "react-bootstrap";
import {QuestionCircle} from "react-bootstrap-icons";

const CustomTooltip = ({active, payload, label}) => {
    const {t, ready} = useTranslation();

    if (!active || !payload?.length || !ready) return null;

    const past = payload.find(p => p.dataKey === 'pastBudget')?.value ?? 0;
    const current = payload.find(p => p.dataKey === 'currentBudget')?.value ?? 0;

    return (
        <div style={tooltipStyles.container}>
            <p style={tooltipStyles.label}>{label}</p>
            <p style={tooltipStyles.text}>{t('chart.doubleBar.pastTotalAverage')}: {past} €</p>
            <p style={tooltipStyles.text}>{t('chart.doubleBar.currentTotalAverage')}: {current} €</p>
        </div>
    );
};

const tooltipStyles = {
    container: {
        backgroundColor: 'white',
        border: '1px solid #ccc',
        padding: 10,
        borderRadius: 8
    },
    label: {margin: 0, fontWeight: 'bold'},
    text: {margin: 0}
};

const CustomBarShape = ({x, y, width, height, index, color, emptyLabel, opacity}) => {
    if (height === 0) {
        return (
            <text
                x={x + width / 2}
                y={y - 5}
                textAnchor="middle"
                fill="#888"
                fontSize={width / 10}
            >
                {emptyLabel}
            </text>
        );
    }

    return (
        <rect
            x={x}
            y={y}
            width={width}
            height={height}
            fill={color}
            fillOpacity={opacity}
        />
    );
};

const DoubleBarChart = ({budgetData}) => {
    const {t, ready} = useTranslation();
    if (!ready) return null;

    const transformedData = budgetData.map(data => ({
        categoryName: t(`category.${data.categoryDto.categoryId}`, {defaultValue: data.categoryDto.name}),
        pastBudget: data.pastBudgetsAverage,
        currentBudget: data.currentBudgetsAverage,
        color: data.categoryDto?.color,
        emojiUnicode: data.categoryDto?.emojiUnicodeRepresentation ?? ''
    }));

    const hasData = transformedData.some(item =>
        item.pastBudget != null || item.currentBudget != null
    );

    return (
        <Container>

            <div style={{width: '100%', height: 600}}>
                <h2 className="text-center d-flex align-items-center justify-content-center gap-2">
                    {t("tooltip.doubleBarChartTitle")}
                    <OverlayTrigger
                        placement="top"
                        overlay={
                            <BootstrapTooltip>
                                {t("tooltip.doubleChartDescription")}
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
                {hasData ? (
                    <ResponsiveContainer width="100%" height={600}>
                        <BarChart data={transformedData}>
                            <CartesianGrid strokeDasharray="3 3"/>
                            <XAxis
                                dataKey="categoryName"
                                tickFormatter={(name) => {
                                    const item = transformedData.find(d => d.categoryName === name);
                                    const emoji = convertToEmoji(item?.emojiUnicode);
                                    return `${emoji}`;
                                }}

                                interval={0}
                                tickSize={15}
                                height={60}
                                tickLine={false}
                                minTickGap={10}
                                style={{fontSize: '12px'}}
                            />
                            <YAxis tickFormatter={(value) => `${value} €`}/>
                            <Tooltip content={<CustomTooltip/>}/>
                            <Bar
                                dataKey="pastBudget"
                                name={t('chart.doubleBar.pastBudget')}
                                shape={(props) => (
                                    <CustomBarShape
                                        {...props}
                                        color={transformedData[props.index].color}
                                        emptyLabel={t('error.noTransactions')}
                                        opacity={0.6}
                                    />
                                )}
                            />
                            <Bar
                                dataKey="currentBudget"
                                name={t('chart.doubleBar.currentBudget')}
                                shape={(props) => (
                                    <CustomBarShape
                                        {...props}
                                        color={transformedData[props.index].color}
                                        emptyLabel={t('error.noTransactions')}
                                        opacity={1}
                                    />
                                )}
                            />
                        </BarChart>
                    </ResponsiveContainer>
                ) : (
                    <div style={{fontSize: 18, color: '#888', textAlign: 'center', marginTop: 100}}>
                        {t('error.noBudgetData')}
                    </div>
                )}
            </div>
        </Container>
    );
};


export default DoubleBarChart;
