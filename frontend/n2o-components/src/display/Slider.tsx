import React, { ComponentType, CSSProperties, FocusEventHandler, useMemo } from 'react'
import isNumber from 'lodash/isNumber'
import classNames from 'classnames'
import BaseSlider, {
    Range,
    createSliderWithTooltip,
    Marks,
    SliderProps as RcSliderProps,
} from 'rc-slider'

import { TBaseInputProps, TBaseProps } from '../types'

import '../styles/controls/Slider.scss'

export type SliderProps = TBaseProps &
Omit<TBaseInputProps<number>, 'value' | 'onChange'> & {
    dotStyle?: CSSProperties
    dots?: boolean
    marks?: Marks
    max?: number
    min?: number
    multiple?: boolean
    onChange(value: number | number[]): void
    pushable?: boolean
    railStyle?: CSSProperties
    showTooltip?: boolean
    step?: number
    style?: boolean
    tooltipPlacement?: string
    trackStyle?: CSSProperties | CSSProperties[]
    value?: number | number[]
    vertical?: boolean
}

type SliderRenderProps = Omit<RcSliderProps, 'value' | 'onChange'> & {
    value?: number | number[]
    onChange?(value: number | number[]): void
    onBlur?: FocusEventHandler
    tipProps?: { placement?: string }
}

type SliderComponent = ComponentType<SliderRenderProps>

const getComponent = (
    multiple: boolean,
    showTooltip: boolean,
): SliderComponent => {
    if (multiple) {
        return (showTooltip ? createSliderWithTooltip(Range) : Range) as SliderComponent
    }

    return (showTooltip ? createSliderWithTooltip(BaseSlider) : BaseSlider) as SliderComponent
}

export const Slider = ({
    multiple = false,
    showTooltip = false,
    tooltipPlacement = 'top',
    vertical = false,
    style,
    className,
    onChange,
    min,
    max,
    step,
    value,
    ...rest
}: SliderProps) => {
    const Component = useMemo(() => getComponent(multiple, showTooltip), [multiple, showTooltip])

    const tooltipProps = { placement: tooltipPlacement }

    const handleAfterChange = (val: number | number[]) => {
        onChange(val)
    }

    /* here the conflict with n2o redux form onBlur */
    const onBlur: FocusEventHandler = event => event

    const valueProps: Pick<SliderRenderProps, 'value'> = {}

    if (multiple) {
        if (Array.isArray(value) && value.length === 2) {
            valueProps.value = value
        }
    } else {
        valueProps.value = isNumber(value)
            ? value
            : min ?? 0
    }

    return (
        <Component
            className={classNames('n2o-slider', className, {
                'n2o-slider--vertical': vertical,
            })}
            tipProps={tooltipProps}
            vertical={vertical}
            min={min}
            max={max}
            step={step}
            onChange={handleAfterChange}
            {...rest}
            {...valueProps}
            onBlur={onBlur}
        />
    )
}
