import React from 'react';
import {Bar, BarChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis} from 'recharts';
import {useTranslation} from 'react-i18next';
import {convertToEmoji} from "../Auth";

const CustomTooltip = ({active, payload, label}) => {
    const {t, ready} = useTranslation();

    if (active && payload && payload.length) {
        const past = payload.find(p => p.dataKey === 'pastBudget')?.value ?? 0;
        const current = payload.find(p => p.dataKey === 'currentBudget')?.value ?? 0;
        if (!ready) return null;

        return (
            <div style={{
                backgroundColor: 'white',
                border: '1px solid #ccc',
                padding: 10,
                borderRadius: 8
            }}>
                <p style={{margin: 0, fontWeight: 'bold'}}>{label}</p>
                <p style={{margin: 0}}>{t('chart.doubleBar.pastTotalAverage')}: {past} €</p>
                <p style={{margin: 0}}>{t('chart.doubleBar.currentTotalAverage')}: {current} €</p>
            </div>
        );
    }

    return null;
};

const DoubleBarChart = ({budgetData}) => {
    const {t, ready} = useTranslation();

    const transformedData = budgetData.map(data => ({
        categoryName: t(`category.${data.categoryDto.categoryId}`, {defaultValue: data.categoryDto.name}),
        pastBudget: data.pastBudgetsAverage,
        currentBudget: data.currentBudgetsAverage,
        pastColor: data.categoryDto?.color,
        currentColor: data.categoryDto?.color,
        emojiUnicode: data.categoryDto?.emojiUnicodeRepresentation ?? ''
    }));
    if (!ready) return null;

    const hasData = transformedData.some(item =>
        (item.pastBudget !== null && item.pastBudget !== undefined) ||
        (item.currentBudget !== null && item.currentBudget !== undefined)
    );

    return (
        <div style={{width: '100%', height: 400}}>
            {hasData ? (
                <ResponsiveContainer>
                    <BarChart data={transformedData}>
                        <CartesianGrid strokeDasharray="3 3"/>
                        <XAxis
                            dataKey="categoryName"
                            tickFormatter={(name) => {
                                const item = transformedData.find(d => d.categoryName === name);
                                const emoji = convertToEmoji(item?.emojiUnicode);
                                return `${emoji} ${name}`;
                            }}
                        />
                        <YAxis tickFormatter={(value) => `${value} €`}/>
                        <Tooltip content={<CustomTooltip/>}/>
                        <Bar
                            dataKey="pastBudget"
                            name={t('chart.doubleBar.pastBudget')}
                            shape={({x, y, width, height, index}) => (
                                <rect
                                    x={x}
                                    y={y}
                                    width={width}
                                    height={height}
                                    fill={transformedData[index].pastColor}
                                    fillOpacity={0.4}
                                />
                            )}
                        />
                        <Bar
                            dataKey="currentBudget"
                            name={t('chart.doubleBar.currentBudget')}
                            shape={({x, y, width, height, index}) => (
                                <rect
                                    x={x}
                                    y={y}
                                    width={width}
                                    height={height}
                                    fill={transformedData[index].currentColor}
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
    );
};

export default DoubleBarChart;
