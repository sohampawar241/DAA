# Python Script Sample File
# Used to demonstrate UDP File Transfer for Script Category

import math

def calculate_stats(numbers):
    total = sum(numbers)
    mean = total / len(numbers)
    variance = sum((x - mean) ** 2 for x in numbers) / len(numbers)
    std_dev = math.sqrt(variance)
    return {
        "count": len(numbers),
        "sum": total,
        "mean": mean,
        "std_dev": std_dev
    }

if __name__ == "__main__":
    data = [12, 45, 67, 89, 34, 23, 78, 90, 56, 43]
    stats = calculate_stats(data)
    print("=== SCRIPT EXECUTION RESULTS ===")
    print(f"Data elements: {data}")
    for k, v in stats.items():
        print(f"  {k}: {v:.2f}")
    print("=== SCRIPT FINISHED SUCCESSFULLY ===")
