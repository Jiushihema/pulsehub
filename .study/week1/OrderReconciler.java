import java.math.BigDecimal;
import java.util.*;

public class OrderReconciler {

    // 方法 1：原地安全删除所有无效订单，并返回清理后的列表
    // 无效条件：order == null，或 orderId/userId 为 null/空白，或 amount == null，或 amount <= 0
    public List<Order> removeInvalidOrders(List<Order> orders) {
        // TODO 1: 如果 orders 本身是 null，直接返回 new ArrayList<>()（防止空指针）
        if (orders == null) {
            return new ArrayList<>();
        }

        // TODO 2: 用 Iterator 安全遍历删除（禁止在增强 for 里直接 orders.remove）
        Iterator<Order> orderIterator = orders.iterator();
        while (orderIterator.hasNext()) {
            Order o = orderIterator.next();
            if (o == null || o.getOrderId() == null || o.getUserId() == null || o.getUserId().isBlank() || o.getOrderId().isBlank() || o.getAmount() == null || o.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
                orderIterator.remove();
            }
        }

        return orders;
    }
    public List<Order> deDuplicateByOrderid(List<Order> orders){
        if(orders==null){
            return new ArrayList<>();
        }
        List<Order> ans=new ArrayList<>();
        HashSet<String> hashOrders=new HashSet<>();
        for(Order o:orders){
            if(!hashOrders.contains(o.getOrderId())){
                hashOrders.add(o.getOrderId());
                ans.add(o);
            }
        }
        return ans;
    }
    public Map<String,BigDecimal> getSumpaidByUser(List<Order> orders){
        if(orders==null){
            return new HashMap<>();
        }
        Map<String,BigDecimal> total=new HashMap<>();

        for(Order o:orders){
            if("PAID".equals(o.getStatus())){
                BigDecimal old= total.getOrDefault(o.getUserId(),BigDecimal.ZERO);
                total.put(o.getUserId(),old.add(o.getAmount()));
            }

        }
        return total;
    }
    public String findMaxSpender(Map<String,BigDecimal> totals){
        String user=null;
        BigDecimal maxAmount=BigDecimal.valueOf(Integer.MIN_VALUE);
        if(totals==null || totals.isEmpty()){
            throw new IllegalArgumentException("统计为空");
        }
        for(Map.Entry<String,BigDecimal> entry:totals.entrySet()){
            if(entry.getValue().compareTo(maxAmount)>=0){
                maxAmount=entry.getValue();
                user=entry.getKey();
            }
        }
        return user;
    }

    public List<String> getHighPaidOrderid(List<Order> orders,BigDecimal threshold){
        return orders.stream()
                .filter(order -> order!=null && order.getAmount()!=null)
                .filter(order -> order.getAmount().compareTo(threshold)>0)
                .filter(order -> "PAID".equals(order.getStatus()))
                .map(order -> order.getOrderId())
                .toList();
    }

    public static void main(String[] args) {
        List<Order> list = new ArrayList<>();
        list.add(null);
        list.add(new Order("O1", "U1", new BigDecimal("19.90"), "PAID"));
        list.add(new Order("O2", "  ", new BigDecimal("50.00"), "PAID"));
        list.add(new Order("O3", "U1", new BigDecimal("-10.00"), "PAID"));
        list.add(new Order("O4", "U2", BigDecimal.ZERO, "PAID"));
        list.add(new Order("O1", "U1", new BigDecimal("19.90"), "PAID"));      // 重复订单
        list.add(new Order("O5", "U1", new BigDecimal("0.10"), "PAID"));       // 测小数精度
        list.add(new Order("O6", "U1", new BigDecimal("99.00"), "CANCELLED")); // 测状态过滤
        list.add(new Order("O7", "U2", new BigDecimal("80.00"), "PAID"));      // 测多用户

        OrderReconciler reconciler = new OrderReconciler();
        List<Order> valid = reconciler.removeInvalidOrders(list);
        System.out.println("1. 清洗后剩余（期望 5）：" + valid.size());

        List<Order> unique = reconciler.deDuplicateByOrderid(valid);
        System.out.println("2. 去重后剩余（期望 4）：" + unique.size());

        Map<String, BigDecimal> totals = reconciler.getSumpaidByUser(unique);
        System.out.println("3. 统计结果（期望 {U1=20.00, U2=80.00}）：" + totals);
        System.out.println("消费最多的大哥是： "+ reconciler.findMaxSpender(totals));

        try {
            reconciler.findMaxSpender(new HashMap<>());
        }catch (Exception e){
            System.out.println("异常信息是：" + e.getMessage());
        }
        System.out.println("超过10的订单号有："+reconciler.getHighPaidOrderid(list,new BigDecimal(10)));
    }
}