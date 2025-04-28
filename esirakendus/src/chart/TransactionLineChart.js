import React from "react";
import {CartesianGrid, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis} from "recharts";
import {formatDate} from "../authentication/Auth";
import i18n from "../i18n";
import {useTranslation} from "react-i18next";

const getVisibleColor = () => {
    const r = Math.floor(Math.random() * 64 + 128);
    const g = Math.floor(Math.random() * 64 + 128);
    const b = Math.floor(Math.random() * 64 + 128);
    return `rgb(${r},${g},${b})`;
};

const transformData = (rawData) => {
    return rawData.map(item => ({
        date: formatDate(item.date, i18n.language),
        ...item.values
    }));
};

const TransactionLineChart = ({rawData}) => {
    const {t, ready} = useTranslation();
    if (!ready) return null;

    const data = transformData(rawData);
    const valueKeys = data.length > 0 ? Object.keys(data[0]).filter(key => key !== 'date') : [];

    const yAxisTickFormatter = (value) => `${value} €`;

    const tooltipContent = ({payload, label}) => {
        if (!payload || payload.length === 0) return null;

        return (
            <div className="custom-tooltip" style={{
                backgroundColor: 'rgba(0, 0, 0, 0.75)',
                color: 'white',
                padding: '10px',
                borderRadius: '8px',
                fontSize: '14px',
            }}>
                <p><strong>{t('date.date')}:</strong> {label}</p>
                {payload.map((entry, index) => (
                    <p key={index} style={{color: entry.stroke}}>
                        {entry.name}: {entry.value} €
                    </p>
                ))}
            </div>
        );
    };

    if (data.length === 0) {
        return (
            <div style={{
                width: '100%',
                height: '300px',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                fontSize: '18px',
                color: '#999'
            }}>
                {t('error.noTransactions')}
            </div>
        );
    }

    return (
        <ResponsiveContainer width="100%" height={300}>
            <LineChart data={data} margin={{top: 20, right: 30, left: 20, bottom: 10}}>
                <CartesianGrid strokeDasharray="3 3"/>
                <XAxis
                    dataKey="date"
                    angle={-10}
                    textAnchor="end"
                />
                <YAxis tickFormatter={yAxisTickFormatter}/>
                <Tooltip content={tooltipContent}/>
                {valueKeys.map((key, index) => (
                    <Line
                        key={key}
                        type="monotone"
                        dataKey={key}
                        stroke={getVisibleColor()}
                        strokeWidth={2}
                    />
                ))}
            </LineChart>
        </ResponsiveContainer>
    );
};

export default TransactionLineChart;
