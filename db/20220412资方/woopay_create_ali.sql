--订单流水表新增还款通知状态
alter table order_log_pay add repay_notify_status char(2)
--修改原先订单流水表还款通知状态
update order_log_pay set repay_notify_status='01' where biz_type='02'

--退款流水表新增客户向资方申请退款状态
alter table order_log_refund add refund_apply_status char(2)

update order_log_refund set refund_apply_status='00'

-- update order_log_refund  set refund_apply_status='01' where REFUND_ID in
-- (select REFUND_ID from order_log_refund where prnt_refund_id in(select prnt_refund_id from order_log_refund
-- where refund_type='01') and refund_type='00' and refund_status in ('3','4','5'))